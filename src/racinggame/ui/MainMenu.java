package racinggame.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class MainMenu extends StackPane {

    private static final double WIDTH = 1000;
    private static final double HEIGHT = 600;

    public MainMenu(Runnable onStart) {
        Canvas desert = new Canvas(WIDTH, HEIGHT);
        drawDesertBackground(desert.getGraphicsContext2D());

        VBox content = new VBox(17);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(40, 70, 38, 76));
        content.setMaxWidth(Double.MAX_VALUE);

        Label brand = new Label("ANU  /  DESERT RACING");
        brand.setStyle("-fx-text-fill: #FFD27A;"
                + "-fx-font-size: 13px;"
                + "-fx-font-weight: bold;");

        Label title = new Label("DESERT\nGRAND PRIX");
        title.setStyle("-fx-text-fill: #FFF8E9;"
                + "-fx-font-size: 54px;"
                + "-fx-font-weight: bold;"
                + "-fx-effect: dropshadow(gaussian, rgba(30,16,9,0.68), 12, 0.2, 0, 4);");

        Label subtitle = new Label(
                "Two racers. One desert circuit. Race to the finish.");
        subtitle.setStyle("-fx-text-fill: #F0DFC6;"
                + "-fx-font-size: 15px;"
                + "-fx-font-weight: bold;");

        Button start = createButton("ENTER THE RACE", "#E8743B", "#FFF8E9");
        start.setOnAction(event -> onStart.run());

        Button exit = createButton("EXIT", "rgba(22,27,31,0.78)", "#FFF8E9");
        exit.setOnAction(event -> System.exit(0));

        VBox controls = new VBox(8, start, exit);
        controls.setAlignment(Pos.CENTER_LEFT);

        Label keyHint = new Label("P1  WASD     ·     P2  ARROW KEYS");
        keyHint.setStyle("-fx-text-fill: #E9D3B5;"
                + "-fx-font-size: 11px;"
                + "-fx-font-weight: bold;");

        content.getChildren().addAll(brand, title, subtitle, controls, keyHint);
        StackPane.setAlignment(content, Pos.CENTER_LEFT);

        getChildren().addAll(desert, content);
        setStyle("-fx-background-color: #6F3E2B;");
    }

    private void drawDesertBackground(GraphicsContext gc) {
        gc.setFill(new LinearGradient(
                0, 0, 0, HEIGHT, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#553C46")),
                new Stop(0.42, Color.web("#D78253")),
                new Stop(1, Color.web("#E5A65F"))));
        gc.fillRect(0, 0, WIDTH, HEIGHT);

        // Soft sunset glow
        gc.setFill(Color.color(1.0, 0.78, 0.48, 0.32));
        gc.fillOval(600, 62, 300, 300);
        gc.setFill(Color.color(1.0, 0.84, 0.62, 0.85));
        gc.fillOval(686, 122, 136, 136);

        // Distant desert ridges
        gc.setFill(Color.web("#8C5350"));
        gc.fillPolygon(
                new double[]{0, 100, 250, 390, 560, 760, 1000, 1000, 0},
                new double[]{340, 274, 315, 251, 313, 258, 323, 470, 470},
                9);

        gc.setFill(Color.web("#B76549"));
        gc.fillPolygon(
                new double[]{0, 125, 285, 460, 620, 790, 1000, 1000, 0},
                new double[]{390, 325, 367, 302, 369, 310, 370, 520, 520},
                9);

        // Foreground dunes
        gc.setFill(new LinearGradient(
                0, 350, 0, HEIGHT, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#D8874E")),
                new Stop(1, Color.web("#9E5238"))));
        gc.fillPolygon(
                new double[]{0, 120, 255, 400, 565, 700, 835, 1000, 1000, 0},
                new double[]{444, 385, 420, 370, 430, 377, 430, 379, 600, 600},
                10);

        gc.setStroke(Color.color(1.0, 0.78, 0.52, 0.30));
        gc.setLineWidth(2);
        gc.beginPath();
        gc.moveTo(0, 477);
        gc.quadraticCurveTo(245, 410, 450, 463);
        gc.quadraticCurveTo(700, 515, 1000, 435);
        gc.stroke();

        gc.setStroke(Color.color(0.39, 0.21, 0.17, 0.26));
        gc.setLineWidth(2);
        gc.beginPath();
        gc.moveTo(40, 531);
        gc.quadraticCurveTo(255, 467, 465, 520);
        gc.quadraticCurveTo(720, 572, 980, 494);
        gc.stroke();

        // A natural stretch of desert road in the foreground
        gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        gc.beginPath();
        gc.moveTo(590, 600);
        gc.bezierCurveTo(690, 522, 853, 557, 1008, 480);
        gc.setStroke(Color.color(0.18, 0.15, 0.14, 0.55));
        gc.setLineWidth(66);
        gc.stroke();

        gc.beginPath();
        gc.moveTo(590, 600);
        gc.bezierCurveTo(690, 522, 853, 557, 1008, 480);
        gc.setStroke(Color.web("#34383A"));
        gc.setLineWidth(54);
        gc.stroke();

        gc.beginPath();
        gc.moveTo(590, 600);
        gc.bezierCurveTo(690, 522, 853, 557, 1008, 480);
        gc.setStroke(Color.color(0.95, 0.89, 0.74, 0.60));
        gc.setLineWidth(2);
        gc.setLineDashes(12, 14);
        gc.stroke();
        gc.setLineDashes();

        drawSmallRaceCar(gc, 804, 515);
    }

    private void drawSmallRaceCar(GraphicsContext gc, double x, double y) {
        gc.save();
        gc.translate(x, y);
        gc.rotate(-13);

        gc.setFill(Color.color(0.08, 0.06, 0.06, 0.45));
        gc.fillOval(-25, 12, 56, 12);

        gc.setFill(Color.web("#101416"));
        gc.fillRoundRect(-19, -8, 8, 22, 4, 4);
        gc.fillRoundRect(13, -8, 8, 22, 4, 4);
        gc.fillRoundRect(-17, -22, 7, 18, 4, 4);
        gc.fillRoundRect(10, -22, 7, 18, 4, 4);

        gc.setFill(Color.web("#F4EADB"));
        gc.fillPolygon(
                new double[]{-9, 0, 9, 13, 8, -8, -13},
                new double[]{-25, -32, -25, 8, 19, 19, 8},
                7);

        gc.setFill(Color.web("#D84E37"));
        gc.fillRoundRect(-5, -19, 10, 32, 5, 5);
        gc.fillRoundRect(-22, -23, 44, 5, 2, 2);
        gc.fillRoundRect(-21, 14, 42, 5, 2, 2);

        gc.setFill(Color.web("#27343B"));
        gc.fillRoundRect(-4, -10, 8, 9, 4, 4);
        gc.restore();
    }

    private Button createButton(String text, String background, String foreground) {
        Button button = new Button(text);
        button.setPrefSize(210, 47);
        button.setStyle(buttonStyle(background, foreground, false));

        button.setOnMouseEntered(event ->
                button.setStyle(buttonStyle(background, foreground, true)));
        button.setOnMouseExited(event ->
                button.setStyle(buttonStyle(background, foreground, false)));

        return button;
    }

    private String buttonStyle(
            String background, String foreground, boolean hovered) {
        String color = hovered
                ? "derive(" + background + ", 12%)"
                : background;
        String border = hovered
                ? "#FFD27A"
                : "rgba(255,248,233,0.32)";

        return "-fx-background-color: " + color + ";"
                + "-fx-text-fill: " + foreground + ";"
                + "-fx-font-size: 13px;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 8;"
                + "-fx-border-color: " + border + ";"
                + "-fx-border-radius: 8;"
                + "-fx-border-width: 1;";
    }
}