package com.example.plzz;

import javafx.animation.KeyFrame;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
import javafx.scene.image.ImageView;
import javafx.scene.control.ProgressIndicator;

import java.io.*;

public class VoterLogin {


    @FXML
    private ProgressIndicator progressIndicator;

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField cnicField;

    @FXML
    private TextField captchaField;

    @FXML
    private Button loginButton;

    @FXML
    private Button backButton;

    @FXML
    private Label messageLabel;

    @FXML
    private Label sloganLabel;

    @FXML
    private Label captchaLabel;

    @FXML
    private CheckBox captchaCheckBox;

    @FXML
    private VBox mainVBox;

    private Timeline typewriter;
    private String generatedCaptcha;
    private final String sloganText = "Your Voice, Your Power!";
    private int sloganIndex = 0;
    public void initialize() {
        progressIndicator.setProgress(ProgressIndicator.INDETERMINATE_PROGRESS);
        progressIndicator.setVisible(true);

        fullNameField.textProperty().addListener((obs, oldText, newText) -> updateProgress());
        cnicField.textProperty().addListener((obs, oldText, newText) -> updateProgress());
        captchaField.textProperty().addListener((obs, oldText, newText) -> updateProgress());
        captchaCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> updateProgress());

        startSloganTypewriterAnimation();
        generateCaptcha();
        setupHoverScaling();

        loginButton.setOnAction(e -> handleLogin());
        backButton.setOnAction(this::setBackButton);
    }


    private void updateProgress() {
        double progress = 0;
        if (!fullNameField.getText().trim().isEmpty()) progress += 0.25;
        if (!cnicField.getText().trim().isEmpty()) progress += 0.25;
        if (!captchaField.getText().trim().isEmpty()) progress += 0.25;
        if (captchaCheckBox.isSelected()) progress += 0.25;

        if (progress > 0) {
            progressIndicator.setProgress(progress);
        } else {
            progressIndicator.setProgress(ProgressIndicator.INDETERMINATE_PROGRESS);
        }
    }


    private void setupHoverScaling() {
        addHoverEffect(fullNameField);
        addHoverEffect(cnicField);
        addHoverEffect(captchaField);
        addHoverEffect(loginButton);
        addHoverEffect(backButton);
        addHoverEffect(mainVBox);
    }

    private void addHoverEffect(javafx.scene.Node node) {
        node.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), node);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
        });

        node.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), node);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
    }

    private void generateCaptcha() {
        int captchaNumber = (int) (Math.random() * 9000) + 1000;
        generatedCaptcha = String.valueOf(captchaNumber);
        captchaLabel.setText(generatedCaptcha);
    }

    private void startSloganTypewriterAnimation() {
        typewriter = new Timeline();
        typewriter.setCycleCount(Timeline.INDEFINITE);

        KeyFrame keyFrame = new KeyFrame(Duration.millis(150), event -> {
            if (sloganIndex > sloganText.length()) {
                sloganLabel.setText("");
                sloganIndex = 0;
            } else {
                sloganLabel.setText(sloganText.substring(0, sloganIndex));
                sloganIndex++;
            }
        });

        typewriter.getKeyFrames().add(keyFrame);
        typewriter.play();
    }

    private void handleLogin() {
        String name = fullNameField.getText().trim();
        String cnic = cnicField.getText().trim();
        String captcha = captchaField.getText().trim();

        if (name.isEmpty() || cnic.isEmpty() || captcha.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Fields", "Please fill all fields.");
        } else if (!captchaCheckBox.isSelected()) {
            showAlert(Alert.AlertType.WARNING, "Captcha Confirmation", "Please confirm the captcha checkbox.");
        } else if (!captcha.equals(generatedCaptcha)) {
            showAlert(Alert.AlertType.ERROR, "Captcha Error", "Wrong captcha. Try again.");
            generateCaptcha();
        } else {
            boolean found = false;

            try {
                File file = new File("resources/data/voters.txt");
                BufferedReader reader = new BufferedReader(new FileReader(file));

                if (reader == null) {
                    showAlert(Alert.AlertType.ERROR, "File Error", "Could not find voters.txt file.");
                    return;
                }

                String line;

                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 2) {
                        String fileName = parts[0].trim();
                        String fileCnic = parts[1].trim();

                        if (fileName.equalsIgnoreCase(name) && fileCnic.equals(cnic)) {
                            found = true;
                            break;
                        }
                    }
                }

                reader.close();
            } catch (Exception e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "File Error", "Something went wrong while reading the file.");
            }

            if (found) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("elections.fxml"));
                    Parent root = loader.load();

                    Elections electionsController = loader.getController();
                    electionsController.setVoterData(name, cnic);

                    Stage stage = new Stage();
                    stage.setTitle("Voting Page");
                    stage.setScene(new Scene(root));
                    stage.show();

                    Stage currentStage = (Stage) loginButton.getScene().getWindow();
                    currentStage.close();

                } catch (Exception ex) {
                    ex.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "FXML Error", "Could not load next screen.");
                }
            } else {
                showAlert(Alert.AlertType.ERROR, "Login Failed", "No voter exists with these credentials.");
                generateCaptcha();
            }
        }
    }

    private void setBackButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("options.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) Stage.getWindows().filtered(Window::isShowing).get(0);
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Login");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }
}
