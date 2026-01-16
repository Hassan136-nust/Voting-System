package com.example.plzz;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
// Make sure to add these imports at the top


import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class Elections {

    String latestElectionName = "";

    @FXML
    private Label electionNameLabel;
    @FXML
    private Label votingOpenLabel;
    @FXML
    private Label voterNameLabel;

    @FXML
    private Label voterCnicLabel;

    @FXML
    private ImageView voterImageView;

    @FXML
    private TilePane candidatesContainer;

    @FXML
    private VBox name;

    @FXML
    private VBox name1;

    @FXML
    private Label timeLeftLabel;
    @FXML
    private Label votingCloseLabel;
    @FXML
    private Label sloganLabel;
    @FXML Button showResults;
    @FXML Button backButton;

    private Timeline progressTimeline;
    private final String sloganText = "One Vote, One Voice, One Future!";
    private int sloganIndex = 0;
    private Timeline typewriter;

    private String openVotingDateStr = "";
    private String closeVotingDateStr = "";
    private String rules = "";

    private Timeline timer; // For updating time every second

    @FXML
    public void initialize() {
        addHoverEffect(showResults);
        loadElectionData();
        loadCandidates();
        animateComponents();
        startTimer();
        startSloganTypewriterAnimation();


    }

    private void animateComponents() {
        TranslateTransition tileTransition = new TranslateTransition(Duration.seconds(1), candidatesContainer);
        tileTransition.setFromX(-600);
        tileTransition.setToX(0);
        tileTransition.play();

        TranslateTransition vboxx = new TranslateTransition(Duration.seconds(1), name);
        vboxx.setFromX(-600);
        vboxx.setToX(0);
        vboxx.play();

        TranslateTransition vbooxx = new TranslateTransition(Duration.seconds(1), name1);
        vbooxx.setFromX(-600);
        vbooxx.setToX(0);
        vbooxx.play();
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

    public void setVoterData(String name, String cnic) {
        voterNameLabel.setText("Voter: " + name);
        voterCnicLabel.setText("CNIC: " + cnic);

        String imagePath = null;
        try (BufferedReader br = new BufferedReader(new FileReader("resources/data/voters.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    String cnicFromFile = parts[1].trim();
                    if (cnicFromFile.equals(cnic)) {
                        imagePath = parts[3].trim();
                        break;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading voters.txt: " + e.getMessage());
        }

        if (imagePath != null) {
            try {
                imagePath = imagePath.replace("\\", "/");
                File file = new File(imagePath);
                if (file.exists()) {
                    Image img = new Image(new FileInputStream(file));
                    voterImageView.setImage(img);
                } else {
                    System.out.println("Image file not found: " + imagePath);
                }
            } catch (Exception e) {
                System.out.println("Error loading image: " + e.getMessage());
            }
        } else {
            System.out.println("Voter image path not found for CNIC: " + cnic);
        }
    }

    private void loadElectionData() {
        try (BufferedReader br = new BufferedReader(new FileReader("resources/data/elections.txt"))) {
            String line;
            String latestOpenVoting = "";
            String latestCloseVoting = "";
            String latestRules = "";

            while ((line = br.readLine()) != null) {
                if (line.startsWith("Election Name:")) {
                    latestElectionName = line.substring("Election Name:".length()).trim();
                } else if (line.startsWith("Open Voting:")) {
                    latestOpenVoting = line.substring("Open Voting:".length()).trim();
                } else if (line.startsWith("Close Voting:")) {
                    latestCloseVoting = line.substring("Close Voting:".length()).trim();
                } else if (line.startsWith("Rules:")) {
                    latestRules = line.substring("Rules:".length()).trim();
                } else if (line.startsWith("------")) {
                    // New election separator, continue
                }
            }

            electionNameLabel.setText(latestElectionName);
            openVotingDateStr = latestOpenVoting;
            closeVotingDateStr = latestCloseVoting;
            rules = latestRules;

            votingOpenLabel.setText("Start Date: " + openVotingDateStr);
            votingCloseLabel.setText("End Date: " + closeVotingDateStr);

        } catch (IOException e) {
            System.out.println("Error reading elections.txt: " + e.getMessage());
        }
    }

    private void startTimer() {
        timer = new Timeline(new KeyFrame(Duration.seconds(1), event -> updateTimeLeft()));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    private void updateTimeLeft() {
        if (openVotingDateStr.isEmpty() || closeVotingDateStr.isEmpty()) return;

        try {
            LocalDate today = LocalDate.now();
            LocalDate openVotingDate = LocalDate.parse(openVotingDateStr);
            LocalDate closeVotingDate = LocalDate.parse(closeVotingDateStr);

            if (today.isBefore(openVotingDate)) {
                long daysLeft = ChronoUnit.DAYS.between(today, openVotingDate);
                timeLeftLabel.setText("Voting opens in: " + daysLeft + " days\nRules: " + rules);
            } else if ((today.isEqual(openVotingDate) || today.isAfter(openVotingDate)) && today.isBefore(closeVotingDate)) {
                long daysLeft = ChronoUnit.DAYS.between(today, closeVotingDate);
                timeLeftLabel.setText("Voting is Open\nDays left to close: " + daysLeft + "\nRules: " + rules);
            } else if (today.isEqual(closeVotingDate) || today.isAfter(closeVotingDate)) {
                timeLeftLabel.setText("Voting Closed\nRules: " + rules);
            }
        } catch (Exception e) {
            System.out.println("Error parsing date: " + e.getMessage());
        }
    }

    public void loadCandidates() {
        try (BufferedReader br = new BufferedReader(new FileReader("resources/data/candidates.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    String candidateName = parts[0].trim();
                    String cnic = parts[1].trim();
                    String partyName = parts[2].trim();
                    String symbolName = parts[3].trim();
                    String symbolImagePath = parts[4].trim().replace("\\", "/");
                    String profileImagePath = parts[5].trim().replace("\\", "/");

                    VBox card = new VBox(20);
                    card.setAlignment(Pos.CENTER);
                    card.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 15; -fx-padding: 20; -fx-effect: dropshadow(gaussian, #3498db, 8, 0.3, 0, 0); -fx-pref-width: 250;");
                    addHoverEffectToTile(card);

                    ImageView candidateImage = new ImageView();
                    candidateImage.setFitWidth(120);
                    candidateImage.setFitHeight(120);
                    File profileFile = new File(profileImagePath);
                    if (profileFile.exists()) {
                        Image img = new Image(new FileInputStream(profileFile));
                        candidateImage.setImage(img);
                    }

                    Label nameLabel = new Label(candidateName);
                    nameLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

                    Label partyLabel = new Label(partyName);
                    partyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #7f8c8d;");

                    ImageView symbolImage = new ImageView();
                    symbolImage.setFitWidth(50);
                    symbolImage.setFitHeight(50);
                    File symbolFile = new File(symbolImagePath);
                    if (symbolFile.exists()) {
                        Image symbol = new Image(new FileInputStream(symbolFile));
                        symbolImage.setImage(symbol);
                    }

                    Button voteButton = new Button("Vote");
                    voteButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 10px 20px; -fx-font-size: 14px;");

                    voteButton.setOnAction(event -> {
                        String currentVoterCnic = voterCnicLabel.getText().replace("CNIC: ", "").trim();
                        LocalDate today = LocalDate.now();
                        LocalDate openVotingDate = LocalDate.parse(openVotingDateStr);
                        LocalDate closeVotingDate = LocalDate.parse(closeVotingDateStr);

                        if (today.isBefore(openVotingDate)) {
                            long daysLeft = ChronoUnit.DAYS.between(today, openVotingDate);
                            showAlert("Voting Closed", "Voting opens in " + daysLeft + " days.");
                            return;
                        }

                        if (today.isAfter(closeVotingDate)) {
                            showAlert("Voting Closed", "Voting is closed.");
                            return;
                        }

                        try {
                            if (hasVoterAlreadyVoted(currentVoterCnic, latestElectionName)) {
                                showAlert("Already Voted", "You have already cast your vote.");
                                return;
                            }
                        } catch (FileNotFoundException e) {
                            throw new RuntimeException(e);
                        }

                        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to cast vote for " + candidateName + "?", ButtonType.YES, ButtonType.NO);
                        confirmAlert.setHeaderText("Confirm Vote");

                        confirmAlert.showAndWait().ifPresent(response -> {
                            if (response == ButtonType.YES) {

                                try (BufferedWriter writer = new BufferedWriter(new FileWriter("resources/data/votes.txt", true))) {
                                    playSuccessSound();
                                    writer.write(currentVoterCnic + "," + candidateName + "," + latestElectionName);
                                    writer.newLine();
                                } catch (IOException e) {
                                    System.out.println("Error writing to votes.txt: " + e.getMessage());
                                }

                                showAlert("Success", "Your vote has been casted.");
                                voteButton.setDisable(true);
                            }
                        });
                    });

                    card.getChildren().addAll(candidateImage, nameLabel, partyLabel, symbolImage, voteButton);
                    candidatesContainer.getChildren().add(card);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading candidates.txt: " + e.getMessage());
        }
    }

    @FXML
    private void onBackButtonAction() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("voter_login.fxml"));

            if (loader.getLocation() == null) {
                System.out.println("Error: options.fxml not found!");
                return;
            }

            Parent root = loader.load();
            Stage stage = (Stage) Stage.getWindows().filtered(Window::isShowing).get(0);
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Login");
            stage.show();



            Stage currentStage = (Stage) backButton.getScene().getWindow();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private boolean hasVoterAlreadyVoted(String cnic, String currentElectionName) throws FileNotFoundException {
        File file = new File("resources/data/votes.txt");
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    String voterCnic = parts[0].trim();
                    String electionName = parts[2].trim();

                    if (voterCnic.equals(cnic) && electionName.equalsIgnoreCase(currentElectionName)) {
                        return true;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading votes.txt: " + e.getMessage());
        }
        return false;
    }


    @FXML
    private void showResults() throws IOException { List<String> electionNames = new ArrayList<>();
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

        ChoiceDialog<String> dialog = new ChoiceDialog<>(electionNames.get(0), electionNames);
        dialog.setTitle("Select Election");
        dialog.setHeaderText("Choose an election to view results:");
        dialog.setContentText("Election:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            String selectedElection = result.get();


            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/plzz/results.fxml"));
            Parent root = loader.load();

            Results controller = loader.getController();
            controller.setCurrentElectionName(selectedElection);
            Stage stage = new Stage();
            stage.setTitle("Election Results - " + selectedElection);
            stage.setScene(new Scene(root));
            stage.show();
        }
    }

    private void addHoverEffect(Button button) {
        button.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), button);
            st.setToX(1.1); // scale up 10%
            st.setToY(1.1);
            st.play();
        });

        button.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), button);
            st.setToX(1.0); // reset to normal
            st.setToY(1.0);
            st.play();
        });
    }


    private void playSuccessSound() {
        String path = getClass().getResource("/sounds/el.mp3").toExternalForm();
        Media sound = new Media(path);
        MediaPlayer mediaPlayer = new MediaPlayer(sound);
        mediaPlayer.play();
    }
    private void addHoverEffectToTile(VBox card) {
        card.setOnMouseEntered(event -> {
            card.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 15; -fx-padding: 20; -fx-effect: dropshadow(gaussian, #ffffff, 8, 0.3, 0, 0);");

            ScaleTransition scaleTransition = new ScaleTransition(Duration.seconds(0.2), card);
            scaleTransition.setToX(1.05);
            scaleTransition.setToY(1.05);
            scaleTransition.play();
        });
        card.setOnMouseExited(event -> {
            card.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 15; -fx-padding: 20; -fx-effect: dropshadow(gaussian, #ffffff, 8, 0.3, 0, 0);");

            ScaleTransition scaleTransition = new ScaleTransition(Duration.seconds(0.2), card);
            scaleTransition.setToX(1);
            scaleTransition.setToY(1);
            scaleTransition.play();
        });
    }
}
