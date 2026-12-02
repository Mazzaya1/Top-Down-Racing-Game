/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.function.Consumer;

/**
 *
 * @author Youssef
 */

public class RaceScreen extends BorderPane {

    private HUD hud;

    public RaceScreen(SelectionScreen.SelectionData data, Consumer<String> onFinish) {

        setStyle("-fx-background-color: #202020;");

        hud = new HUD();
        setTop(hud);

        Pane track = createTrack();
        setCenter(track);

        Label player1 = new Label("PLAYER 1: " + data.player1Vehicle);

        Label player2 = new Label("PLAYER 2: " + data.player2Vehicle);

        player1.setTextFill(Color.WHITE);
        player2.setTextFill(Color.WHITE);

        javafx.scene.layout.HBox players =new javafx.scene.layout.HBox(30, player1, player2);

        players.setAlignment(Pos.CENTER);
        setBottom(players);
    }

    private Pane createTrack() {

        Pane track = new Pane();

        track.setStyle("-fx-background-color: #333333;");

        Rectangle road = new Rectangle(100, 50, 800, 450);

        road.setFill(Color.DARKGRAY);

        Rectangle line = new Rectangle(490, 50, 5, 450);

        line.setFill(Color.WHITE);

        track.getChildren().addAll(road, line);

        return track;
    }
}