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
public class WinnerScreen extends VBox {
    
    public WinnerScreen(String winner,Runnable onRestart,Runnable onMainMenu) {

        setAlignment(Pos.CENTER);
        setSpacing(25);

        setStyle("-fx-background-color: #151515;");

        Label title = new Label("RACE FINISHED!");

        title.setStyle("-fx-font-size: 40px;" +"-fx-font-weight: bold;" +"-fx-text-fill: white;");

        Label winnerLabel = new Label("WINNER: " + winner);

        winnerLabel.setStyle("-fx-font-size: 28px;" +"-fx-text-fill: #00d4ff;");

        Button restartButton = new Button("PLAY AGAIN");

        Button menuButton = new Button("MAIN MENU");

        restartButton.setOnAction(e -> onRestart.run());

        menuButton.setOnAction(e -> onMainMenu.run()
        );

        getChildren().addAll(title,winnerLabel,restartButton,menuButton);
    }
}
