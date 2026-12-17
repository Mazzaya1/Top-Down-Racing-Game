/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package racinggame.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

/**
 *
 * @author Youssef
 */
public class RacingGame extends Application {

    private Stage stage;
    private RaceScreen currentRaceScreen;
    private SelectionScreen.SelectionData lastRaceData;

    public void start(Stage primaryStage) {
        stage = primaryStage;

        stage.setTitle("ANU DESERT | 2026");
        stage.setResizable(false);
        showMainMenu();
        stage.show();
    }

    public void showMainMenu() {
        MainMenu menu = new MainMenu(() -> showSelectionScreen());
        Scene scene = new Scene(menu, 1000, 600);
        stage.setScene(scene);
    }

    public void showSelectionScreen() {
        SelectionScreen selection = new SelectionScreen(data -> showRaceScreen(data), () -> showMainMenu());
        Scene scene = new Scene(selection, 1000, 600);
        stage.setScene(scene);
    }

    public void showRaceScreen(SelectionScreen.SelectionData data) {
        lastRaceData = data;
        currentRaceScreen = new RaceScreen(data, winner -> showWinnerScreen(winner));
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

        WinnerScreen screen = new WinnerScreen(winner,
                () -> showRaceScreen(lastRaceData == null
                        ? new SelectionScreen.SelectionData("SportsCar", "Truck", 3)
                        : lastRaceData),
                () -> showMainMenu());

        Scene scene = new Scene(screen, 1000, 600);
        stage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
