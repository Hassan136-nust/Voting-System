package com.example.plzz;

import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
import javafx.scene.transform.Scale;

import java.io.*;
import java.util.*;

public class Results {
@FXML
private Button backButton;
    @FXML
    private PieChart pieChart;

    @FXML
    private Label electionNameLabel;

    @FXML
    private VBox results;

    private String currentElectionName;

    public void initialize() {
        addHoverEffect(backButton);
    }

    public void setCurrentElectionName(String name) {
        this.currentElectionName = name;
        System.out.println("Election name set to: " + name);
        loadResults();
    }

    private void loadResults() {
        System.out.println("Loading results...");
        HashMap<String, Integer> voteCounts = countVotes();
        HashSet<String> allCandidates = loadCandidates();
        System.out.println("Vote map: " + voteCounts);

        Platform.runLater(() -> {
            pieChart.getData().clear();
            results.getChildren().clear();

            if (allCandidates.isEmpty()) {
                System.out.println("No candidates found for election: " + currentElectionName);
                return;
            }

            electionNameLabel.setText(currentElectionName);

            // Create a list of candidates with their vote counts
            List<Map.Entry<String, Integer>> sortedCandidates = new ArrayList<>();
            for (String candidate : allCandidates) {
                int voteCount = voteCounts.getOrDefault(candidate, 0);
                sortedCandidates.add(new AbstractMap.SimpleEntry<>(candidate, voteCount));
            }

            // Sort the list by vote count in descending order
            sortedCandidates.sort((entry1, entry2) -> Integer.compare(entry2.getValue(), entry1.getValue()));

            // Loop through the sorted candidates and add them to the results VBox
            for (Map.Entry<String, Integer> entry : sortedCandidates) {
                String candidate = entry.getKey();
                int voteCount = entry.getValue();

                if (voteCount > 0) {
                    PieChart.Data data = new PieChart.Data(candidate + " (" + voteCount + ")", voteCount);
                    pieChart.getData().add(data);

                    // Add hover effect to pie slice
                    data.getNode().addEventHandler(javafx.scene.input.MouseEvent.MOUSE_ENTERED, e -> scaleNode(data.getNode(), 1.15));
                    data.getNode().addEventHandler(javafx.scene.input.MouseEvent.MOUSE_EXITED, e -> scaleNode(data.getNode(), 1.0));
                }

                // Create label for candidate result
                Label candidateResultLabel = new Label(candidate + ": " + voteCount + " votes");
                candidateResultLabel.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 20px; -fx-text-fill: #000000;");

                // Add hover effect to label
                candidateResultLabel.setOnMouseEntered(e -> scaleNode(candidateResultLabel, 1.1));
                candidateResultLabel.setOnMouseExited(e -> scaleNode(candidateResultLabel, 1.0));

                results.getChildren().add(candidateResultLabel);
            }

            // Create bar chart
            CategoryAxis xAxis = new CategoryAxis();
            xAxis.setLabel("Candidate");

            NumberAxis yAxis = new NumberAxis();
            yAxis.setLabel("Votes");

            BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
            barChart.setTitle("Vote Distribution");
            barChart.setLegendVisible(false);
            barChart.setCategoryGap(3);
            barChart.setBarGap(2);
            barChart.setPrefHeight(400);
            barChart.setPrefWidth(800);
            barChart.setStyle("-fx-background-color: transparent;");

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            for (String candidate : allCandidates) {
                int voteCount = voteCounts.getOrDefault(candidate, 0);
                XYChart.Data<String, Number> data = new XYChart.Data<>(candidate, voteCount);
                series.getData().add(data);
            }
            barChart.getData().add(series);
            results.getChildren().add(barChart);

            // Apply styling
            PauseTransition pause = new PauseTransition(Duration.millis(300));
            pause.setOnFinished(e -> {
                // Style pie chart labels
                for (Node node : pieChart.lookupAll(".chart-pie-label")) {
                    if (node instanceof Text text) {
                        text.setFill(Color.BLACK);
                        text.setStyle("-fx-font-weight: bold;");
                    }
                }

                // Style pie chart legend
                Node legend = pieChart.lookup(".chart-legend");
                if (legend != null) {
                    legend.setStyle("-fx-background-color: transparent;");
                    legend.setTranslateX(5);
                    legend.setTranslateY(0);
                }

                for (Node node : pieChart.lookupAll(".chart-legend-item")) {
                    if (node instanceof Label label) {
                        label.setTextFill(Color.BLACK);
                        label.setStyle("-fx-font-weight: bold;");
                    }
                }

                // Style pie chart title
                for (Node node : pieChart.lookupAll(".chart-title")) {
                    if (node instanceof Text text) {
                        text.setFill(Color.BLACK);
                    }
                }

                // Style pie chart lines
                for (Node line : pieChart.lookupAll(".chart-line")) {
                    line.setStyle("-fx-stroke: black;");
                }

                // Style bar chart bars
                for (XYChart.Data<String, Number> data : series.getData()) {
                    Node barNode = data.getNode();
                    if (barNode != null) {
                        barNode.setStyle("-fx-bar-fill:#f37921; -fx-stroke: black; -fx-stroke-width: 2px;");
                        barNode.setOnMouseEntered(ev -> scaleNode(barNode, 1.15));
                        barNode.setOnMouseExited(ev -> scaleNode(barNode, 1.0));
                    }
                }
            });
            pause.play();
        });
    }



    // Utility method to scale a node with animation
    private void scaleNode(Node node, double scale) {
        node.setScaleX(scale);
        node.setScaleY(scale);
    }

    private HashMap<String, Integer> countVotes() {
        HashMap<String, Integer> voteMap = new HashMap<>();
        HashSet<String> allCandidates = loadCandidates();

        try (BufferedReader reader = new BufferedReader(new FileReader("resources/data/votes.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    String candidate = parts[1].trim();
                    String election = parts[2].trim();

                    if (election.equalsIgnoreCase(currentElectionName) && allCandidates.contains(candidate)) {
                        voteMap.put(candidate, voteMap.getOrDefault(candidate, 0) + 1);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading votes.txt: " + e.getMessage());
        }

        return voteMap;
    }
    @FXML
    private void onBackButtonAction() {
        Stage currentStage = (Stage) backButton.getScene().getWindow();
        currentStage.close();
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


    private HashSet<String> loadCandidates() {
        HashSet<String> candidates = new HashSet<>();

        try (BufferedReader br = new BufferedReader(new FileReader("resources/data/candidates.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length > 0) {
                    candidates.add(parts[0].trim());
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading candidates.txt: " + e.getMessage());
        }

        return candidates;
    }
}
