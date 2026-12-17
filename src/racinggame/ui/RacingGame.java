package racinggame.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.stage.Stage;
import racinggame.ui.SelectionScreen.SelectionData;

public class RacingGame extends Application {

    private Stage stage;
    private RaceScreen currentRaceScreen;
    private SelectionData lastRaceData;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("ANU Desert Racing");
        stage.getIcons().add(createDesertTrackIcon());
        stage.setResizable(false);
        showMainMenu();
        stage.show();
    }

    private WritableImage createDesertTrackIcon() {
        Canvas canvas = new Canvas(64, 64);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        gc.setFill(new LinearGradient(
                0, 0, 0, 64, false,
                javafx.scene.paint.CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#81505A")),
                new Stop(0.55, Color.web("#D78353")),
                new Stop(1, Color.web("#DDA15C"))));
        gc.fillRoundRect(0, 0, 64, 64, 14, 14);

        gc.setFill(Color.web("#E7AD70"));
        gc.fillOval(37, 8, 15, 15);
        gc.setFill(Color.web("#A9573D"));
        gc.fillPolygon(
                new double[]{0, 15, 27, 39, 53, 64, 64, 0},
                new double[]{37, 29, 36, 27, 35, 28, 64, 64},
                8);

        gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        gc.beginPath();
        gc.moveTo(12, 68);
        gc.quadraticCurveTo(23, 47, 43, 50);
        gc.quadraticCurveTo(54, 51, 68, 35);
        gc.setStroke(Color.web("#272A2D"));
        gc.setLineWidth(15);
        gc.stroke();

        gc.beginPath();
        gc.moveTo(12, 68);
        gc.quadraticCurveTo(23, 47, 43, 50);
        gc.quadraticCurveTo(54, 51, 68, 35);
        gc.setStroke(Color.color(1, 0.91, 0.73, 0.78));
        gc.setLineWidth(1.2);
        gc.setLineDashes(4, 4);
        gc.stroke();
        gc.setLineDashes();

        gc.save();
        gc.translate(38, 49);
        gc.rotate(12);
        gc.setFill(Color.web("#101416"));
        gc.fillRoundRect(-8, -5, 4, 12, 2, 2);
        gc.fillRoundRect(4, -5, 4, 12, 2, 2);
        gc.setFill(Color.web("#F4EADB"));
        gc.fillRoundRect(-4, -8, 8, 17, 4, 4);
        gc.setFill(Color.web("#D84E37"));
        gc.fillRoundRect(-9, -8, 18, 3, 2, 2);
        gc.fillRoundRect(-9, 7, 18, 3, 2, 2);
        gc.restore();

        WritableImage image = new WritableImage(64, 64);
        canvas.snapshot(null, image);
        return image;
    }

    public void showMainMenu() {
        MainMenu menu = new MainMenu(this::showSelectionScreen);
        stage.setScene(new Scene(menu, 1000, 600));
    }

    public void showSelectionScreen() {
        SelectionScreen selection = new SelectionScreen(
                this::showRaceScreen,
                this::showMainMenu);
        stage.setScene(new Scene(selection, 1000, 600));
    }

    public void showRaceScreen(SelectionData data) {
        lastRaceData = data;
        currentRaceScreen = new RaceScreen(
                data,
                winner -> showWinnerScreen(winner));

        Scene scene = new Scene(currentRaceScreen, 1000, 600);
        scene.setOnKeyPressed(this::handleKeyPressed);
        scene.setOnKeyReleased(this::handleKeyReleased);
        stage.setScene(scene);
    }

    private void handleKeyPressed(KeyEvent event) {
        if (currentRaceScreen != null) {
            currentRaceScreen.handleKeyPressed(event.getCode());
        }
    }

    private void handleKeyReleased(KeyEvent event) {
        if (currentRaceScreen != null) {
            currentRaceScreen.handleKeyReleased(event.getCode());
        }
    }

    public void showWinnerScreen(String winner) {
        if (currentRaceScreen != null) {
            currentRaceScreen.stop();
        }

        WinnerScreen screen = new WinnerScreen(
                winner,
                () -> showRaceScreen(lastRaceData == null
                        ? new SelectionData("Sports Car", "Truck", 3)
                        : lastRaceData),
                this::showMainMenu);

        stage.setScene(new Scene(screen, 1000, 600));
    }

    public static void main(String[] args) {
        launch(args);
    }
}