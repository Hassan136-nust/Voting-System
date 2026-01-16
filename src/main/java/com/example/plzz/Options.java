package com.example.plzz;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;
import javafx.scene.input.MouseEvent;
import javafx.animation.ScaleTransition;
import javafx.stage.Window;
import javafx.util.Duration;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;

public class Options {
    @FXML
    private Button adminButton;
    @FXML
    private Button voterButton;
    @FXML
    private Button exitButton;
    @FXML
    private AnchorPane rootPane;

    @FXML
    private void initialize() {
        // Initially position buttons off-screen to the right
        if (adminButton != null) {
            adminButton.setTranslateX(500);
            animateButtonIn(adminButton, 0);
        }
        if (voterButton != null) {
            voterButton.setTranslateX(500);
            animateButtonIn(voterButton, 100);
        }
        if (exitButton != null) {
            exitButton.setTranslateX(500);
            animateButtonIn(exitButton, 200);
        }

        addHoverEffect(adminButton);
        addHoverEffect(voterButton);
        addHoverEffect(exitButton);
    }

    private void animateButtonIn(Button button, long delayMillis) {
        TranslateTransition slideIn = new TranslateTransition(Duration.millis(500), button);
        slideIn.setFromX(500);
        slideIn.setToX(0);
        slideIn.setDelay(Duration.millis(delayMillis));
        slideIn.setInterpolator(Interpolator.EASE_OUT);

        // Optional fade-in effect
        FadeTransition fadeIn = new FadeTransition(Duration.millis(500), button);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.setDelay(Duration.millis(delayMillis));

        ParallelTransition parallelTransition = new ParallelTransition(slideIn, fadeIn);
        parallelTransition.play();
    }

    @FXML
    private void handleBackButton() {
        playClickSound();
        Stage stage = (Stage) exitButton.getScene().getWindow();
        stage.close();
    }

    private void addHoverEffect(Button button) {
        // Scale up on hover
        button.setOnMouseEntered((MouseEvent e) -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), button);
            st.setToX(1.1);
            st.setToY(1.1);
            st.play();
        });

        button.setOnMouseExited((MouseEvent e) -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), button);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
    }

    @FXML
    private void adminbuttonOnAction() {
        playClickSound();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("admin_login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) Stage.getWindows().filtered(Window::isShowing).get(0);
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Login");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();


            // Close current Options window
            Stage currentStage = (Stage) adminButton.getScene().getWindow();
            currentStage.close();

        }
    }

    @FXML
    private void VoterbuttonOnAction() {
        playClickSound();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("voter_login.fxml"));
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

    private void playClickSound() {
        try {
            String path = getClass().getResource("/sounds/click.wav").toExternalForm();
            if (path == null) {
                System.out.println("Click sound file not found!");
                return;
            }

            Media sound = new Media(path);
            MediaPlayer clickPlayer = new MediaPlayer(sound);
            clickPlayer.setVolume(0.7); // Adjust volume (0.0 to 1.0)
            clickPlayer.play();
        } catch (Exception e) {
            System.out.println("Error playing click sound: " + e.getMessage());
        }
    }


}
