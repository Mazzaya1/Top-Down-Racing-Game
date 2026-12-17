package racinggame.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 *
 * @author Youssef
 */
public class MainMenu extends VBox {

    public MainMenu(Runnable onStart) {
        setAlignment(Pos.CENTER);
        setSpacing(12);
        setPadding(new Insets(26, 50, 22, 50));
        setStyle("-fx-background-color: linear-gradient(to bottom right, #171e27, #292a2c 56%, #5b3d2c);"
                + "-fx-border-color: #bd7942; -fx-border-width: 4;");

        Label eyebrow = new Label("ANU RACESPORTS  /  SEASON 2026");
        eyebrow.setStyle("-fx-font-size: 13px; -fx-text-fill: #e3a457; -fx-font-weight: bold; -fx-letter-spacing: 3px;");

        Label title = new Label("ANU DESERT RACE");
        title.setStyle("-fx-font-size: 56px; -fx-font-weight: bold; -fx-text-fill: #f4ead7;"
                + "-fx-effect: dropshadow(gaussian, rgba(225, 137, 73, 0.45), 16, 0.25, 0, 3);");

        Label subtitle = new Label("TWO DRIVERS. ONE RACE. NOTHING BETWEEN YOU AND THE FINISH.");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #c9b7a0; -fx-font-weight: bold; -fx-letter-spacing: 1.4px;");

        Canvas trackBadge = createTrackBadge();
        Button startButton = createButton("ENTER THE RACE", "#c87339", "#fff3df");
        Button exitButton = createButton("EXIT", "#343b43", "#f4ead7");
        startButton.setOnAction(event -> onStart.run());
        exitButton.setOnAction(event -> System.exit(0));

        HBox actions = new HBox(14, startButton, exitButton);
        actions.setAlignment(Pos.CENTER);

        Label controls = new Label("P1  WASD     ·     P2  ARROW KEYS");
        controls.setStyle("-fx-font-size: 11px; -fx-text-fill: #9ea6aa; -fx-font-weight: bold; -fx-letter-spacing: 1.2px;");
        getChildren().addAll(eyebrow, title, subtitle, trackBadge, actions, controls);
    }

    private Canvas createTrackBadge() {
        Canvas badge = new Canvas(520, 132);
        GraphicsContext gc = badge.getGraphicsContext2D();
        gc.setFill(Color.color(0.04, 0.06, 0.08, 0.42));
        gc.fillRoundRect(8, 9, 504, 114, 26, 26);

        gc.setFill(Color.web("#4b4d4e"));
        gc.fillRoundRect(17, 8, 486, 104, 52, 52);
        gc.setStroke(Color.web("#20262c"));
        gc.setLineWidth(20);
        gc.strokeRoundRect(27, 18, 466, 84, 42, 42);
        gc.setStroke(Color.color(0.95, 0.9, 0.79, 0.74));
        gc.setLineWidth(2);
        gc.setLineDashes(13, 11);
        gc.strokeRoundRect(27, 18, 466, 84, 42, 42);
        gc.setLineDashes();

        gc.setFill(Color.web("#be8450"));
        gc.fillRoundRect(167, 42, 186, 36, 14, 14);
        gc.setFill(Color.web("#29323a"));
        gc.fillRoundRect(205, 45, 110, 30, 10, 10);
        gc.setFill(Color.web("#e6a45f"));
        gc.setFont(Font.font("Arial", FontWeight.BLACK, 18));
        gc.fillText("ANU", 240, 66);

        gc.setFill(Color.web("#f2eee4"));
        gc.fillRect(251, 8, 18, 13);
        gc.setFill(Color.web("#25292c"));
        gc.fillRect(260, 8, 9, 6);
        gc.fillRect(251, 15, 9, 6);
        gc.setFill(Color.web("#53c5d8"));
        gc.fillOval(374, 21, 18, 10);
        gc.setFill(Color.web("#f07852"));
        gc.fillOval(126, 88, 18, 10);
        return badge;
    }

    private Button createButton(String text, String background, String foreground) {
        Button button = new Button(text);
        button.setPrefWidth(205);
        button.setPrefHeight(48);
        button.setStyle("-fx-background-color: " + background + "; -fx-text-fill: " + foreground + ";"
                + "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 8;"
                + "-fx-border-color: rgba(244, 234, 215, 0.2); -fx-border-radius: 8; -fx-border-width: 1;");
        String normalStyle = button.getStyle();
        button.setOnMouseEntered(event -> button.setStyle("-fx-background-color: derive(" + background + ", 14%);"
                + "-fx-text-fill: " + foreground + "; -fx-font-size: 14px; -fx-font-weight: bold;"
                + "-fx-background-radius: 8; -fx-border-color: #e3a457; -fx-border-radius: 8; -fx-border-width: 1;"));
        button.setOnMouseExited(event -> button.setStyle(normalStyle));
        return button;
    }
}
