/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 *
 * @author Youssef
 */

public class MainMenu extends VBox {

    public MainMenu(Runnable onStart) {

        setAlignment(Pos.CENTER);
        setSpacing(30);

        setStyle("-fx-background-color: #151515;");

        Label title = new Label("TWO DOWN");
        title.setStyle("-fx-font-size: 55px;" +"-fx-font-weight: bold;" +"-fx-text-fill: white;");

        Label subtitle = new Label("RACING GAME");
        subtitle.setStyle("-fx-font-size: 22px;" +"-fx-text-fill: #00d4ff;");

        Button startButton = new Button("START GAME");
        Button exitButton = new Button("EXIT");

        styleButton(startButton);
        styleButton(exitButton);

        startButton.setOnAction(e -> onStart.run());

        exitButton.setOnAction(e ->System.exit(0));

        getChildren().addAll(title, subtitle, startButton, exitButton);
    }

    private void styleButton(Button button) {

        button.setPrefWidth(220);
        button.setPrefHeight(45);

        button.setStyle("-fx-background-color: #00bcd4;" +"-fx-text-fill: white;" +"-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +"-fx-background-radius: 8;");
    }
}
