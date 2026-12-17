/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.function.Consumer;

/**
 *
 * @author Youssef
 */
public class SelectionScreen extends VBox {

    private ComboBox<String> player1Vehicle;
    private ComboBox<String> player2Vehicle;
    private ComboBox<Integer> lapsChoice;
    private TextField player1Name;
    private TextField player2Name;

    public static class SelectionData {
        public final String player1Vehicle;
        public final String player2Vehicle;
        public final String player1Name;
        public final String player2Name;
        public final int laps;

        public SelectionData(String player1Vehicle, String player2Vehicle, int laps) {
            this(player1Vehicle, player2Vehicle, laps, "Player 1", "Player 2");
        }

        public SelectionData(String player1Vehicle, String player2Vehicle, int laps,
                             String player1Name, String player2Name) {
            this.player1Vehicle = player1Vehicle;
            this.player2Vehicle = player2Vehicle;
            this.player1Name = normalizePlayerName(player1Name, "Player 1");
            this.player2Name = normalizePlayerName(player2Name, "Player 2");
            this.laps = laps;
        }

        private static String normalizePlayerName(String name, String fallback) {
            if (name == null || name.trim().isEmpty()) return fallback;
            return name.trim();
        }
    }

    public SelectionScreen(Consumer<SelectionData> onStart, Runnable onBack) {
        setAlignment(Pos.CENTER);
        setSpacing(22);
        setPadding(new Insets(30, 64, 30, 64));
        setStyle("-fx-background-color: linear-gradient(to bottom right, #171e27, #292c31 55%, #49382b);"
                + "-fx-border-color: #bd7942; -fx-border-width: 4;");

        Label series = new Label("ANU DESERT GP  /  2026");
        series.setStyle("-fx-font-size: 13px; -fx-text-fill: #e3a457; -fx-font-weight: bold; -fx-letter-spacing: 3px;");
        Label title = new Label("BUILD YOUR GRID");
        title.setStyle("-fx-font-size: 34px; -fx-text-fill: #f4ead7; -fx-font-weight: bold;");
        Label subtitle = new Label("Choose your drivers, machines, and race distance");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #c1b5a4;");

        player1Name = createNameField("Player 1");
        player2Name = createNameField("Player 2");
        player1Vehicle = createVehicleCombo("Sports Car");
        player2Vehicle = createVehicleCombo("Truck");

        VBox p1Card = createPlayerCard("DRIVER 01", "#58d4df", player1Name, player1Vehicle);
        VBox p2Card = createPlayerCard("DRIVER 02", "#ff9764", player2Name, player2Vehicle);
        HBox driverCards = new HBox(22, p1Card, p2Card);
        driverCards.setAlignment(Pos.CENTER);

        Label lapsLabel = new Label("LAPS");
        lapsLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #e3a457; -fx-font-weight: bold; -fx-letter-spacing: 2px;");
        lapsChoice = new ComboBox<>();
        lapsChoice.getItems().addAll(1, 2, 3, 5, 7);
        lapsChoice.setValue(3);
        lapsChoice.setPrefWidth(100);
        lapsChoice.setStyle(inputStyle());
        VBox lapsBox = new VBox(5, lapsLabel, lapsChoice);
        lapsBox.setAlignment(Pos.CENTER);

        Button startButton = createStyledButton("START DESERT RUN", "#c87339");
        Button backButton = createStyledButton("BACK TO GARAGE", "#39434d");
        HBox actions = new HBox(14, backButton, startButton);
        actions.setAlignment(Pos.CENTER);

        startButton.setOnAction(e -> {
            if (player1Vehicle.getValue() == null || player2Vehicle.getValue() == null) {
                return;
            }
            SelectionData data = new SelectionData(
                player1Vehicle.getValue(),
                player2Vehicle.getValue(),
                lapsChoice.getValue(),
                player1Name.getText(),
                player2Name.getText()
            );
            onStart.accept(data);
        });

        backButton.setOnAction(e -> onBack.run());

        getChildren().addAll(series, title, subtitle, driverCards, lapsBox, actions);
    }

    private VBox createPlayerCard(String title, String accent, TextField name, ComboBox<String> vehicle) {
        Label driverTitle = new Label(title);
        driverTitle.setStyle("-fx-font-size: 12px; -fx-text-fill: " + accent + "; -fx-font-weight: bold; -fx-letter-spacing: 2px;");
        Label nameLabel = new Label("DRIVER NAME");
        nameLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #aeb7bb; -fx-font-weight: bold;");
        Label carLabel = new Label("VEHICLE");
        carLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #aeb7bb; -fx-font-weight: bold;");
        VBox card = new VBox(9, driverTitle, nameLabel, name, carLabel, vehicle);
        card.setPadding(new Insets(16));
        card.setPrefWidth(385);
        card.setStyle("-fx-background-color: rgba(9, 14, 19, 0.78); -fx-background-radius: 12;"
                + "-fx-border-color: " + accent + "; -fx-border-radius: 12; -fx-border-width: 1;");
        return card;
    }

    private TextField createNameField(String defaultName) {
        TextField field = new TextField(defaultName);
        field.setPromptText("Type a driver name");
        field.setPrefWidth(340);
        field.setMaxWidth(Double.MAX_VALUE);
        field.setStyle(inputStyle());
        field.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= 16 ? change : null));
        return field;
    }

    private String inputStyle() {
        return "-fx-background-color: #252d35; -fx-text-fill: #f4ead7; -fx-prompt-text-fill: #82909a;"
                + "-fx-font-size: 14px; -fx-background-radius: 7; -fx-border-color: #46515a;"
                + "-fx-border-radius: 7; -fx-border-width: 1;";
    }

    private ComboBox<String> createVehicleCombo(String defaultValue) {
        ComboBox<String> combo = new ComboBox<>();

        combo.getItems().addAll("Sports Car", "Truck", "Bike");
        combo.setValue(defaultValue);

        combo.setPrefWidth(340);
        combo.setStyle(inputStyle());

        return combo;
    }

    private Button createStyledButton(String text, String color) {
        Button button = new Button(text);
        button.setPrefWidth(200);
        button.setPrefHeight(46);
        button.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 10;"
        );

        String lighterColor = lightenColor(color, 24);

        button.setOnMouseEntered(e -> button.setStyle(
            "-fx-background-color: " + lighterColor + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 10;"
        ));

        button.setOnMouseExited(e -> button.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 10;"
        ));

        return button;
    }

    private String lightenColor(String hexColor, int amount) {
        if (hexColor.startsWith("#")) {
            try {
                int r = Integer.parseInt(hexColor.substring(1, 3), 16);
                int g = Integer.parseInt(hexColor.substring(3, 5), 16);
                int b = Integer.parseInt(hexColor.substring(5, 7), 16);

                r = Math.min(255, r + amount);
                g = Math.min(255, g + amount);
                b = Math.min(255, b + amount);

                return String.format("#%02x%02x%02x", r, g, b);
            } catch (Exception e) {
                return hexColor;
            }
        }
        return hexColor;
    }
}
