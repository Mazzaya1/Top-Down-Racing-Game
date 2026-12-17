package racinggame.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.animation.Interpolator;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public class SelectionScreen extends VBox {

    private static final String[] VEHICLES = {"Sports Car", "Truck", "Bike"};

    private final RacerCarousel racer1;
    private final RacerCarousel racer2;
    private final ComboBox<Integer> lapsChoice;

    public static class SelectionData {
        public final String player1Vehicle;
        public final String player2Vehicle;
        public final String player1Name;
        public final String player2Name;
        public final int laps;

        public SelectionData(
                String player1Vehicle, String player2Vehicle, int laps) {
            this(player1Vehicle, player2Vehicle, laps, "", "");
        }

        public SelectionData(
                String player1Vehicle,
                String player2Vehicle,
                int laps,
                String player1Name,
                String player2Name) {
            this.player1Vehicle = player1Vehicle;
            this.player2Vehicle = player2Vehicle;
            this.player1Name = normalizeName(player1Name, "Racer 1");
            this.player2Name = normalizeName(player2Name, "Racer 2");
            this.laps = laps;
        }

        private static String normalizeName(String name, String fallback) {
            return name == null || name.trim().isEmpty()
                    ? fallback
                    : name.trim();
        }
    }

    public SelectionScreen(
            Consumer<SelectionData> onStart,
            Runnable onBack) {
        setAlignment(Pos.CENTER);
        setSpacing(13);
        setPadding(new Insets(18, 34, 18, 34));
        setStyle("-fx-background-color: linear-gradient(to bottom, "
                + "#553C46 0%, #A75F49 52%, #C8784D 100%);");

        Label title = new Label("BUILD YOUR GRID");
        title.setStyle("-fx-text-fill: #FFF8E9;"
                + "-fx-font-size: 29px;"
                + "-fx-font-weight: bold;");

        Label subtitle = new Label("Choose a name and machine for each racer");
        subtitle.setStyle("-fx-text-fill: #F3DEC5; -fx-font-size: 13px;");

        racer1 = new RacerCarousel("RACER 01", "#48D6C4", "Sports Car");
        racer2 = new RacerCarousel("RACER 02", "#FF9764", "Truck");

        HBox racers = new HBox(16, racer1, racer2);
        racers.setAlignment(Pos.CENTER);

        Label lapsLabel = new Label("RACE DISTANCE  ·  LAPS");
        lapsLabel.setStyle("-fx-text-fill: #FFF0D9;"
                + "-fx-font-size: 11px; -fx-font-weight: bold;");

        lapsChoice = new ComboBox<>();
        lapsChoice.getItems().addAll(1, 2, 3, 5, 7);
        lapsChoice.setValue(3);
        lapsChoice.setPrefWidth(130);
        styleComboBox(lapsChoice);

        VBox lapsBox = new VBox(5, lapsLabel, lapsChoice);
        lapsBox.setAlignment(Pos.CENTER);

        Button backButton = createButton("BACK", "#593C35", "#FFF8E9");
        Button startButton = createButton("START RACE", "#E8743B", "#FFF8E9");

        backButton.setOnAction(event -> onBack.run());
        startButton.setOnAction(event -> onStart.accept(new SelectionData(
                racer1.getSelectedVehicle(),
                racer2.getSelectedVehicle(),
                lapsChoice.getValue(),
                racer1.getName(),
                racer2.getName())));

        HBox actions = new HBox(12, backButton, startButton);
        actions.setAlignment(Pos.CENTER);

        getChildren().addAll(title, subtitle, racers, lapsBox, actions);
    }

    private <T> void styleComboBox(ComboBox<T> combo) {
        combo.setStyle("-fx-background-color: #3B3030;"
                + "-fx-text-fill: white;"
                + "-fx-font-size: 13px;"
                + "-fx-background-radius: 7;"
                + "-fx-border-color: rgba(255,248,233,0.45);"
                + "-fx-border-radius: 7;");

        combo.setCellFactory(list -> new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
                setTextFill(Color.WHITE);
                setStyle("-fx-background-color: #3B3030;"
                        + "-fx-padding: 7 10 7 10;");
            }
        });

        combo.setButtonCell(new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
                setTextFill(Color.WHITE);
                setStyle("-fx-background-color: transparent;"
                        + "-fx-padding: 4 8 4 8;");
            }
        });
    }

    private Button createButton(
            String text, String background, String foreground) {
        Button button = new Button(text);
        button.setPrefSize(180, 42);
        button.setStyle("-fx-background-color: " + background + ";"
                + "-fx-text-fill: " + foreground + ";"
                + "-fx-font-size: 12px;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 8;"
                + "-fx-border-color: rgba(255,248,233,0.35);"
                + "-fx-border-radius: 8;"
                + "-fx-border-width: 1;");
        return button;
    }

    private static class RacerCarousel extends VBox {

        private final String accent;
        private final TextField nameField;
        private final StackPane gallery;
        private final List<StackPane> cards = new ArrayList<>();
        private final Label currentVehicleLabel;
        private int selectedIndex;

        RacerCarousel(String racerTitle, String accent, String defaultVehicle) {
            this.accent = accent;
            selectedIndex = indexOf(defaultVehicle);

            setAlignment(Pos.CENTER);
            setSpacing(8);
            setPadding(new Insets(12));
            setPrefWidth(455);
            setStyle("-fx-background-color: rgba(37,34,34,0.88);"
                    + "-fx-background-radius: 12;"
                    + "-fx-border-color: rgba(255,248,233,0.36);"
                    + "-fx-border-radius: 12;"
                    + "-fx-border-width: 1;");

            Label title = new Label(racerTitle);
            title.setStyle("-fx-text-fill: " + accent
                    + "; -fx-font-size: 11px; -fx-font-weight: bold;");

            nameField = new TextField();
            nameField.setPromptText("Type racer name");
            nameField.setPrefWidth(390);
            nameField.setMaxWidth(Double.MAX_VALUE);
            nameField.setStyle("-fx-background-color: #302B2A;"
                    + "-fx-text-fill: #FFF8E9;"
                    + "-fx-prompt-text-fill: #BDB0A3;"
                    + "-fx-font-size: 13px;"
                    + "-fx-background-radius: 7;"
                    + "-fx-border-color: #6B5A50;"
                    + "-fx-border-radius: 7;");
            nameField.setTextFormatter(new TextFormatter<String>(change ->
                    change.getControlNewText().length() <= 16 ? change : null));

            currentVehicleLabel = new Label();
            currentVehicleLabel.setStyle("-fx-text-fill: #FFF0D9;"
                    + "-fx-font-size: 12px; -fx-font-weight: bold;");

            gallery = new StackPane();
            gallery.setPrefSize(396, 142);
            gallery.setMinSize(396, 142);
            gallery.setMaxSize(396, 142);
            gallery.setClip(new javafx.scene.shape.Rectangle(396, 142));

            for (int i = 0; i < VEHICLES.length; i++) {
                StackPane card = createVehicleCard(VEHICLES[i]);
                cards.add(card);
                gallery.getChildren().add(card);
            }

            Button left = arrowButton("‹");
            Button right = arrowButton("›");
            left.setOnAction(event -> moveSelection(-1));
            right.setOnAction(event -> moveSelection(1));

            HBox carouselRow = new HBox(5, left, gallery, right);
            carouselRow.setAlignment(Pos.CENTER);

            getChildren().addAll(title, nameField, currentVehicleLabel, carouselRow);
            updateCardPositions(false);
        }

        private StackPane createVehicleCard(String vehicleName) {
            VBox content = new VBox(4);
            content.setAlignment(Pos.CENTER);

            Canvas preview = new Canvas(88, 76);
            drawVehiclePreview(preview.getGraphicsContext2D(), vehicleName);

            Label name = new Label(vehicleName);
            name.setStyle("-fx-text-fill: #FFF8E9;"
                    + "-fx-font-size: 10px; -fx-font-weight: bold;");

            content.getChildren().addAll(preview, name);

            StackPane card = new StackPane(content);
            card.setPrefSize(118, 128);
            card.setMinSize(118, 128);
            card.setMaxSize(118, 128);
            card.setStyle("-fx-background-color: rgba(22,24,25,0.78);"
                    + "-fx-background-radius: 9;"
                    + "-fx-border-color: rgba(255,248,233,0.20);"
                    + "-fx-border-radius: 9;"
                    + "-fx-border-width: 1;");

            int cardIndex = indexOf(vehicleName);
            card.setOnMouseClicked(event -> selectIndex(cardIndex, true));
            return card;
        }

        private void drawVehiclePreview(GraphicsContext gc, String vehicleName) {
            gc.setFill(Color.color(0.86, 0.57, 0.33, 0.18));
            gc.fillOval(8, 7, 72, 60);

            if ("Sports Car".equals(vehicleName)) {
                drawFormulaPreview(gc);
            } else if ("Truck".equals(vehicleName)) {
                drawTruckPreview(gc);
            } else {
                drawBikePreview(gc);
            }
        }

        private void drawFormulaPreview(GraphicsContext gc) {
            gc.setFill(Color.web("#101416"));
            gc.fillRoundRect(15, 27, 10, 20, 4, 4);
            gc.fillRoundRect(63, 27, 10, 20, 4, 4);
            gc.fillRoundRect(20, 11, 9, 18, 4, 4);
            gc.fillRoundRect(59, 11, 9, 18, 4, 4);

            gc.setFill(Color.web("#F4EADB"));
            gc.fillPolygon(
                    new double[]{44, 34, 31, 35, 53, 57, 54},
                    new double[]{5, 15, 36, 62, 62, 36, 15},
                    7);
            gc.setFill(Color.web("#D84E37"));
            gc.fillRoundRect(39, 13, 10, 44, 5, 5);
            gc.fillRoundRect(22, 12, 40, 6, 2, 2);
            gc.fillRoundRect(21, 55, 42, 6, 2, 2);
            gc.setFill(Color.web("#26343A"));
            gc.fillRoundRect(40, 26, 8, 12, 4, 4);
        }

        private void drawTruckPreview(GraphicsContext gc) {
            gc.setFill(Color.web("#111719"));
            gc.fillRoundRect(21, 15, 12, 18, 4, 4);
            gc.fillRoundRect(55, 15, 12, 18, 4, 4);
            gc.fillRoundRect(21, 46, 12, 18, 4, 4);
            gc.fillRoundRect(55, 46, 12, 18, 4, 4);

            gc.setFill(new LinearGradient(
                    0, 20, 0, 60, false,
                    javafx.scene.paint.CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#F0EEE4")),
                    new Stop(1, Color.web("#9DA9A8"))));
            gc.fillRoundRect(29, 8, 30, 57, 7, 7);
            gc.setFill(Color.web("#25343B"));
            gc.fillRoundRect(34, 12, 20, 12, 4, 4);
            gc.setStroke(Color.web("#727C7D"));
            gc.setLineWidth(1.5);
            gc.strokeLine(33, 34, 55, 34);
            gc.strokeLine(33, 42, 55, 42);
            gc.strokeLine(33, 50, 55, 50);
        }

        private void drawBikePreview(GraphicsContext gc) {
            gc.setStroke(Color.web("#111719"));
            gc.setLineWidth(5);
            gc.strokeOval(35, 5, 18, 18);
            gc.strokeOval(35, 52, 18, 18);

            gc.setStroke(Color.web("#B8C5C6"));
            gc.setLineWidth(2);
            gc.strokeLine(44, 18, 44, 57);

            gc.setFill(Color.web("#D84E37"));
            gc.fillPolygon(
                    new double[]{44, 33, 37, 44, 51, 55},
                    new double[]{12, 27, 48, 58, 48, 27},
                    6);
            gc.setFill(Color.web("#26343A"));
            gc.fillOval(39, 28, 10, 13);
            gc.setFill(Color.web("#F4EADB"));
            gc.fillOval(40, 16, 8, 8);
        }

        private Button arrowButton(String arrow) {
            Button button = new Button(arrow);
            button.setPrefSize(34, 46);
            button.setStyle("-fx-background-color: rgba(31,26,24,0.82);"
                    + "-fx-text-fill: #FFF1D7;"
                    + "-fx-font-size: 27px;"
                    + "-fx-font-weight: bold;"
                    + "-fx-background-radius: 8;"
                    + "-fx-border-color: rgba(255,248,233,0.38);"
                    + "-fx-border-radius: 8;");
            return button;
        }

        private void moveSelection(int direction) {
            selectIndex((selectedIndex + direction + VEHICLES.length)
                    % VEHICLES.length, true);
        }

        private void selectIndex(int index, boolean animate) {
            selectedIndex = index;
            updateCardPositions(animate);
        }

        private void updateCardPositions(boolean animate) {
            currentVehicleLabel.setText(
                    VEHICLES[selectedIndex].toUpperCase()
                    + "   ·   " + (selectedIndex + 1) + " / " + VEHICLES.length);

            for (int i = 0; i < cards.size(); i++) {
                StackPane card = cards.get(i);
                int role = (i - selectedIndex + VEHICLES.length) % VEHICLES.length;
                double targetX = role == 0 ? 0 : role == 1 ? 128 : -128;
                double targetScale = role == 0 ? 1.0 : 0.84;

                card.setStyle(role == 0
                        ? "-fx-background-color: rgba(42,39,36,0.98);"
                                + "-fx-background-radius: 9;"
                                + "-fx-border-color: " + accent + ";"
                                + "-fx-border-radius: 9; -fx-border-width: 2;"
                        : "-fx-background-color: rgba(22,24,25,0.68);"
                                + "-fx-background-radius: 9;"
                                + "-fx-border-color: rgba(255,248,233,0.18);"
                                + "-fx-border-radius: 9; -fx-border-width: 1;");

                if (animate) {
                    TranslateTransition slide =
                            new TranslateTransition(Duration.millis(260), card);
                    slide.setToX(targetX);
                    slide.setInterpolator(Interpolator.EASE_BOTH);
                    slide.play();

                    ScaleTransition scale =
                            new ScaleTransition(Duration.millis(260), card);
                    scale.setToX(targetScale);
                    scale.setToY(targetScale);
                    scale.setInterpolator(Interpolator.EASE_BOTH);
                    scale.play();
                } else {
                    card.setTranslateX(targetX);
                    card.setScaleX(targetScale);
                    card.setScaleY(targetScale);
                }

                card.toFront();
            }
        }

        private int indexOf(String vehicle) {
            for (int i = 0; i < VEHICLES.length; i++) {
                if (VEHICLES[i].equals(vehicle)) {
                    return i;
                }
            }
            return 0;
        }

        String getSelectedVehicle() {
            return VEHICLES[selectedIndex];
        }

        String getName() {
            return nameField.getText();
        }
    }
}