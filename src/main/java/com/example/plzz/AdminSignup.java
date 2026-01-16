package com.example.plzz;

import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamException;
import java.awt.Dimension;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.concurrent.Task;
import javafx.scene.layout.Pane;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

public class AdminSignup {

    @FXML private TextField txtFullName;
    @FXML private TextField txtUsername;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPassword;
    @FXML private ImageView imgProfile;
    @FXML private Button btnUpload;
    @FXML private Button btnSignUp;
    @FXML private Button btnCancel;

    private String imagePath = "";

    @FXML
    public void initialize() {
        applyHoverEffect(btnSignUp);
        applyHoverEffect(btnCancel);
        applyHoverEffect(btnUpload);
        applyHoverEffect(txtFullName);
        applyHoverEffect(txtUsername);
        applyHoverEffect(txtEmail);
        applyHoverEffect(txtPassword);
        applyHoverEffect(imgProfile);
    }

    private void applyHoverEffect(javafx.scene.Node node) {
        node.setOnMouseEntered(e -> {
            node.setScaleX(1.05);
            node.setScaleY(1.05);
        });
        node.setOnMouseExited(e -> {
            node.setScaleX(1.0);
            node.setScaleY(1.0);
        });
    }

    @FXML
    private void handleUploadImage() {
        // Create an alert dialog to choose between uploading or taking a picture
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Choose Profile Picture Option");
        alert.setHeaderText(null);
        alert.setContentText("Would you like to upload a picture from your PC or take a picture using your camera?");

        ButtonType uploadButton = new ButtonType("Upload from PC");
        ButtonType cameraButton = new ButtonType("Take a Picture");
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(uploadButton, cameraButton, cancelButton);

        // Show the dialog and wait for the user's response
        alert.showAndWait().ifPresent(response -> {
            if (response == uploadButton) {
                handleUploadFromPC();
            } else if (response == cameraButton) {
                handleTakePicture();
            }
        });
    }

    private void handleUploadFromPC() {
        Stage stage = (Stage) btnUpload.getScene().getWindow();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Profile Picture");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );

        File selectedFile = fileChooser.showOpenDialog(stage);
        if (selectedFile != null) {
            try {
                File destDir = new File("admin_pictures");
                if (!destDir.exists()) {
                    destDir.mkdirs();
                }

                File destFile = new File(destDir, txtUsername.getText() + ".png");
                Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                imagePath = destFile.getAbsolutePath();
                imgProfile.setImage(new Image(destFile.toURI().toString()));
            } catch (IOException e) {
                showAlert("Failed to upload image: " + e.getMessage());
            }
        }
    }
    @FXML
    private void handleTakePicture() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Choose Upload Option");
        alert.setHeaderText("Upload Image");
        alert.setContentText("Do you want to upload from PC or take a picture?");

        ButtonType uploadFromPC = new ButtonType("Upload from PC");
        ButtonType takePicture = new ButtonType("Take Picture");
        ButtonType cancel = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(uploadFromPC, takePicture, cancel);

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent()) {
            if (result.get() == uploadFromPC) {
                handleUploadImage(); // Your existing upload method
            } else if (result.get() == takePicture) {
                Webcam webcam = Webcam.getDefault();
                if (webcam == null) {
                    showAlert("No webcam detected!");
                    return;
                }

                webcam.setViewSize(new Dimension(640, 480));

                try {
                    webcam.open();
                } catch (WebcamException e) {
                    showAlert("Error opening webcam: " + e.getMessage());
                    return;
                }

                Stage stage = new Stage();
                StackPane root = new StackPane();
                Canvas canvas = new Canvas(640, 480);
                root.getChildren().add(canvas);

                Scene scene = new Scene(root, 640, 520); // Extra height for the button
                stage.setTitle("Take Picture");
                stage.setScene(scene);
                stage.show();

                Thread previewThread = new Thread(() -> {
                    while (webcam.isOpen()) {
                        try {
                            BufferedImage image = webcam.getImage();
                            if (image != null) {
                                Platform.runLater(() -> {
                                    Image fxImage = SwingFXUtils.toFXImage(image, null);
                                    canvas.getGraphicsContext2D().drawImage(fxImage, 0, 0);
                                });
                            }
                        } catch (Exception ex) {
                            Platform.runLater(() -> showAlert("Failed to capture webcam image."));
                        }
                    }
                });
                previewThread.setDaemon(true);
                previewThread.start();

                Button btnCapture = new Button("Capture Picture");
                btnCapture.setTranslateY(230); // Push button slightly down
                root.getChildren().add(btnCapture);

                btnCapture.setOnAction(e -> {
                    BufferedImage capturedImage = webcam.getImage();
                    if (capturedImage != null) {
                        try {
                            File dir = new File("admin_pictures");
                            if (!dir.exists()) dir.mkdirs();

                            String filename = txtUsername.getText().trim();
                            if (filename.isEmpty()) filename = "captured_user";

                            File outputFile = new File(dir, filename + ".png");
                            ImageIO.write(capturedImage, "png", outputFile);

                            imagePath = outputFile.getAbsolutePath();

                            imgProfile.setImage(new Image(outputFile.toURI().toString()));
                            showAlert("Picture captured successfully!");
                        } catch (IOException ex) {
                            showAlert("Failed to save captured image: " + ex.getMessage());
                        }
                    }

                    stage.close();
                    webcam.close();
                });

                // Close window safely if user exits it
                stage.setOnCloseRequest(event -> {
                    if (webcam.isOpen()) webcam.close();
                });
            }
        }
    }



    // This is the single showAlert method that you should keep
    private void showAlert(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Info");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    @FXML
    private void handleSignUp() {
        String fullName = txtFullName.getText();
        String username = txtUsername.getText();
        String email = txtEmail.getText();
        String password = txtPassword.getText();

        if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showAlert("All fields are required!");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.(com|org|net|edu|gov|pk|info)$")) {
            showAlert("Please enter a valid email with a proper domain (e.g., .com, .org).");
            return;
        }


        if (imagePath.isEmpty()) {
            showAlert("Please upload a profile picture.");
            return;
        }

        if (isEmailOrUsernameTaken(email, username)) {
            return;
        }

        saveAdminData(fullName, username, email, password, imagePath);

        // Create and show loading spinner
        ProgressIndicator loader = new ProgressIndicator();
        loader.setLayoutX(824);  // Adjust based on your UI layout
        loader.setLayoutY(717);
        loader.setStyle("-fx-scale-x: 1.5; -fx-scale-y: 1.5;");

        // Get root node and add loader to it
        Pane root = (Pane) txtFullName.getScene().getRoot(); // make sure your root is a Pane or subclass
        root.getChildren().add(loader);

        // Background task to send email
        Task<Void> sendEmailTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                EmailSender.send(email, "Welcome to the Admin Panel!",
                        "Hi " + fullName + ",\n\nYou have been successfully registered as an admin.\n\nUsername: " + username +
                                ".\n\nPassword: " + password + "\n\nRegards,\nVoteFusion Team");
                return null;
            }
        };
        sendEmailTask.setOnSucceeded(event -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText(null);
            alert.setContentText("Admin successfully signed up! A confirmation email has been sent.");
            alert.showAndWait();
            loadLoginPage();
        });

        sendEmailTask.setOnFailed(event -> {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Email Error");
            alert.setHeaderText(null);
            alert.setContentText("Sign-up succeeded but email failed to send.");
            alert.showAndWait();
            loadLoginPage();
        });

        // Start the task in a new thread
        new Thread(sendEmailTask).start();
    }

    private boolean isEmailOrUsernameTaken(String email, String username) {
        try (BufferedReader reader = new BufferedReader(new FileReader("resources/data/admin.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    String existingUsername = parts[1];
                    String existingEmail = parts[2];

                    if (existingUsername.equals(username)) {
                        showAlert("Username already exists. Please choose a different one.");
                        return true;
                    }
                    if (existingEmail.equals(email)) {
                        showAlert("Email already exists. Please choose a different one.");
                        return true;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading the file: " + e.getMessage());
        }
        return false;
    }

    private void saveAdminData(String fullName, String username, String email, String password, String imagePath) {
        try {
            File adminFile = new File("resources/data/admin.txt");
            File parentDir = adminFile.getParentFile();
            if (!parentDir.exists()) {
                if (!parentDir.mkdirs()) {
                    System.out.println("Failed to create directories!");
                    return;
                }
            }

            FileWriter writer = new FileWriter(adminFile, true);
            writer.write(fullName + "," + username + "," + email + "," + password + "," + imagePath + "\n");
            writer.close();

            System.out.println("Admin data saved to: " + adminFile.getAbsolutePath());
        } catch (IOException e) {
            System.out.println("Error saving admin data:");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCancel() {
        loadLoginPage();
    }

    private void loadLoginPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("admin_login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) btnCancel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            showAlert("Failed to load login page: " + e.getMessage());
        }
    }
}
