/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import java.util.function.Consumer;

/**
 *
 * @author Youssef
 */
public class SelectionScreen extends VBox {

    private ComboBox<String> player1Vehicle;
    private ComboBox<String> player2Vehicle;
    private ComboBox<Integer> lapsChoice;

    public static class SelectionData {

        public final String player1Vehicle;
        public final String player2Vehicle;
        public final int laps;

        public SelectionData(String player1Vehicle,String player2Vehicle,int laps) {

            this.player1Vehicle = player1Vehicle;
            this.player2Vehicle = player2Vehicle;
            this.laps = laps;
        }
    }

    public SelectionScreen(Consumer<SelectionData> onStart,Runnable onBack) {

        setAlignment(Pos.CENTER);
        setSpacing(20);

        setStyle("-fx-background-color: #202020;");

        Label title = new Label("SELECT YOUR VEHICLES");

        title.setStyle("-fx-font-size: 30px;" +"-fx-text-fill: white;" +"-fx-font-weight: bold;");

        Label p1Label = createLabel("PLAYER 1");
        Label p2Label = createLabel("PLAYER 2");
        Label lapsLabel = createLabel("NUMBER OF LAPS");

        player1Vehicle = createVehicleCombo();
        player2Vehicle = createVehicleCombo();

        lapsChoice = new ComboBox<>();
        lapsChoice.getItems().addAll(1, 3, 5);
        lapsChoice.setValue(3);

        Button startButton = new Button("START RACE");
        Button backButton = new Button("BACK");

        startButton.setOnAction(e -> {

            SelectionData data = new SelectionData(
                player1Vehicle.getValue(),
                player2Vehicle.getValue(),
                lapsChoice.getValue()
            );

            onStart.accept(data);
        });

        backButton.setOnAction(e -> onBack.run());

        getChildren().addAll(title,p1Label,player1Vehicle,p2Label,player2Vehicle,lapsLabel,
                lapsChoice,startButton,backButton);
    }

    private ComboBox<String> createVehicleCombo() {

        ComboBox<String> combo = new ComboBox<>();

        combo.getItems().addAll("SportsCar", "Truck","Bike");

        combo.setValue("SportsCar");

        return combo;
    }

    private Label createLabel(String text) {

        Label label = new Label(text);

        label.setStyle("-fx-text-fill: white;" +"-fx-font-size: 17px;");

        return label;
    }
}
