/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package racinggame.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;


/**
 *
 * @author Youssef
 */
public class HUD extends HBox {

    private Label speedLabel;
    private Label timerLabel;
    private Label lapLabel;
    private Label checkpointLabel;
    private Label positionLabel;

    public HUD() {

        setAlignment(Pos.CENTER);
        setSpacing(25);
        setPrefHeight(65);

        setStyle("-fx-background-color: #111111;" +"-fx-padding: 10;");

        speedLabel = new Label("Speed: 0");
        timerLabel = new Label("Time: 0");
        lapLabel = new Label("Lap: 0");
        checkpointLabel = new Label("Checkpoints: 0");
        positionLabel = new Label("Position: 1st");

        getChildren().addAll(speedLabel, timerLabel, lapLabel, checkpointLabel, positionLabel);

        updateStyle();
    }

    private void updateStyle() {

        for (javafx.scene.Node node : getChildren()) {

            if (node instanceof Label) {

                ((Label) node).setStyle("-fx-text-fill: white;" +"-fx-font-size: 15px;" +
                    "-fx-font-weight: bold;");
            }
        }
    }

    public void updateSpeed(double speed) {
        speedLabel.setText(
            String.format("Speed: %.0f", speed)
        );
    }

    public void updateTimer(int seconds) {
        timerLabel.setText("Time: " + seconds);
    }

    public void updateLap(int currentLap, int totalLaps) {
        lapLabel.setText(
            "Lap: " + currentLap + "/" + totalLaps
        );
    }

    public void updateCheckpoints(int passed) {
        checkpointLabel.setText(
            "Checkpoints: " + passed
        );
    }

    public void updatePosition(String position) {
        positionLabel.setText(
            "Position: " + position
        );
    }
}
