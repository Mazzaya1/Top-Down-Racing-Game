/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package racinggame.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;

/**
 *
 * @author Youssef
 */
public class HUD extends HBox {

    private Label speedLabel;
    private Label timerLabel;
    private Label lapLabel;
    private Label checkpointLabel;

    public HUD() {
        setAlignment(Pos.CENTER);
        setSpacing(30);
        setPrefHeight(65);
        setPadding(new Insets(10, 20, 10, 20));

        setStyle("-fx-background-color: #0f0f1a; -fx-background-radius: 0 0 15 15;");

        speedLabel = new Label("⚡ SPEED: 0");
        timerLabel = new Label("⏱ TIME: 0s");
        lapLabel = new Label("🏁 LAPS: 0/3");
        checkpointLabel = new Label("📍 CP: 0/6");
        updateStyle();
        getChildren().addAll(speedLabel, timerLabel, lapLabel, checkpointLabel);
    }

    private void updateStyle() {
        for (javafx.scene.Node node : getChildren()) {
            if (node instanceof Label) {
                ((Label) node).setStyle("-fx-text-fill: #ffffff; -fx-font-size: 16px; -fx-font-weight: bold;");
            }
        }
    }

    public void updateSpeed(double speed) {
        speedLabel.setText(String.format("⚡ SPEED: %.0f", speed));
    }

    public void updateTimer(double seconds) {
        timerLabel.setText(String.format("⏱ TIME: %.0fs", seconds));
    }

    public void updateLap(int currentLap, int totalLaps) {
        lapLabel.setText(String.format("🏁 LAPS: %d/%d", currentLap, totalLaps));
    }

    public void updateCheckpoints(int passed) {
    }

    public Label getSpeedLabel() { return speedLabel; }
    public Label getTimerLabel() { return timerLabel; }
    public Label getLapLabel() { return lapLabel; }
    public Label getCheckpointLabel() { return checkpointLabel; }
}