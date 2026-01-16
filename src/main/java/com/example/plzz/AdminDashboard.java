package com.example.plzz;

import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.Parent;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class AdminDashboard implements Initializable {

    @FXML
    private Button viewResultsButton;

    @FXML
    private Button manageCandidatesButton;

    @FXML
    private Button manageVotersButton;

    @FXML
    private Button manageElectionsButton;
    @FXML
    private Button homeButton;

    @FXML
    private ImageView adminImageView;

    @FXML
    private Label adminNameLabel;

    private String loggedInUsername;
    private String loggedInPassword;

    private Parent adminDashboardRoot;

    @FXML
    private void handleHomeButton() {
        try {
            // Load options.fxml
            FXMLLoader loader = new FXMLLoader(getClass().getResource("options.fxml"));
            Parent root = loader.load();

            // Create new stage for options
            Stage newStage = new Stage();
            newStage.setTitle("Options");
            newStage.setScene(new Scene(root));
            newStage.show();

            // Close the current window
            Stage currentStage = (Stage) homeButton.getScene().getWindow();
            currentStage.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    // Setter method to receive credentials from login screen
    public void setLoggedInCredentials(String username, String password) {
        this.loggedInUsername = username;
        this.loggedInPassword = password;
    }

    // Method to load admin info for the logged-in user only
    public void loadAdminInfo() {
        String filePath = "resources/data/admin.txt";
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");

                // Make sure the line has enough fields
                if (parts.length >= 5) {
                    String name = parts[0];
                    String username = parts[1];
                    String password = parts[3];
                    String imagePath = parts[4];

                    // Only display info if username and password match
                    if (username.equals(loggedInUsername) && password.equals(loggedInPassword)) {
                        adminNameLabel.setText(name);

                        if (!imagePath.isEmpty()) {
                            Image adminImage = new Image("file:" + imagePath);
                            adminImageView.setImage(adminImage);
                        } else {
                            adminImageView.setImage(null);
                        }
                        break; // Found the correct user, stop reading
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Initialize method to load admin info after setting credentials
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        scaleButtons(viewResultsButton);
        scaleButtons(manageCandidatesButton);
        scaleButtons(manageVotersButton);
        scaleButtons(manageElectionsButton);
        scaleButtons(homeButton);

        Platform.runLater(() -> {
            animateSlideFromLeft(viewResultsButton);
            animateSlideFromLeft(manageCandidatesButton);
            animateSlideFromLeft(manageVotersButton);
            animateSlideFromLeft(manageElectionsButton);
            animateSlideFromLeft(homeButton);
            animateSlideFromLeft(adminImageView);
        });
    }

    // Setter method to store the root of the current dashboard
    public void setAdminDashboardRoot(Parent root) {
        this.adminDashboardRoot = root;
    }

    @FXML
    private void handleViewResults(ActionEvent event) throws IOException {
        // 1. Load election names from elections.txt
        List<String> electionNames = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("resources/data/elections.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Election Name:")) {
                    String name = line.substring("Election Name:".length()).trim();
                    if (!electionNames.contains(name)) {
                        electionNames.add(name);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading elections.txt: " + e.getMessage());
            return;
        }

        if (electionNames.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "No elections found.");
            alert.setHeaderText("No Data");

            alert.showAndWait();
            return;
        }

        // 2. Show dialog to choose one election
        ChoiceDialog<String> dialog = new ChoiceDialog<>(electionNames.get(0), electionNames);
        dialog.setTitle("Select Election");
        dialog.setHeaderText("Choose an election to view results:");
        dialog.setContentText("Election:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            String selectedElection = result.get();

            // 3. Load results.fxml and pass election name to Results controller
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/plzz/results.fxml"));
            Parent root = loader.load();

            Results controller = loader.getController();
            controller.setCurrentElectionName(selectedElection);  // You need to create this method in Results

            Stage stage = new Stage();
            stage.setTitle("Election Results - " + selectedElection);
            stage.setScene(new Scene(root));
            stage.show();
        }
    }

    @FXML
    private void handleManageVoters(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("manage_voters.fxml"));
            Parent root = loader.load();

            Stage newStage = new Stage();
            newStage.setTitle("Manage Voters");
            newStage.setScene(new Scene(root));
            newStage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleManageCandidates(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("manage_candidates.fxml"));
            Parent root = loader.load();

            Stage newStage = new Stage();
            newStage.setTitle("Manage Candidates");
            newStage.setScene(new Scene(root));
            newStage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    private void handleManageElections(ActionEvent event) {
        try {
            // Load the new FXML file
            FXMLLoader loader = new FXMLLoader(getClass().getResource("manage_elections.fxml"));
            Parent root = loader.load();

            // Open a new window instead of replacing the existing one
            Stage stage = new Stage(); // Yeh line badli gayi hai
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Manage Elections");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private void scaleButtons(Button button) {
        button.setOnMouseEntered(e -> {
            button.setScaleX(1.1);
            button.setScaleY(1.1);
        });

        button.setOnMouseExited(e -> {
            button.setScaleX(1.0);
            button.setScaleY(1.0);
        });
    }
    private void animateFromTop(Node node) {
        TranslateTransition transition = new TranslateTransition(Duration.seconds(0.8), node);
        transition.setFromY(-100); // Start above the visible area
        transition.setToY(0);      // Move to original position
        transition.setCycleCount(1);
        transition.play();
    }
    private void animateSlideFromLeft(Node node) {
        double screenWidth = javafx.stage.Screen.getPrimary().getBounds().getWidth();

        TranslateTransition transition = new TranslateTransition(Duration.seconds(1), node);
        transition.setFromX(-screenWidth); // Start far to the left of the screen
        transition.setToX(0);              // Slide into position
        transition.setCycleCount(1);
        transition.play();
    }



}
