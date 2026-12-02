/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package racinggame.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 *
 * @author Youssef
 */
public class RacingGame extends Application {

    private Stage stage;

    public void start(Stage primaryStage) {

        stage = primaryStage;

        stage.setTitle("Two Down Racing Game");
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

        SelectionScreen selection = new SelectionScreen(data -> showRaceScreen(data),() -> showMainMenu());

        Scene scene = new Scene(selection, 1000, 600);
        stage.setScene(scene);
    }

  public void showRaceScreen(SelectionScreen.SelectionData data) {

    RaceScreen race = new RaceScreen(data,winner -> showWinnerScreen(winner));

    Scene scene = new Scene(race, 1000, 600);

    stage.setScene(scene);
}

    public void showWinnerScreen(String winner) {

        WinnerScreen screen = new WinnerScreen(winner,() -> showRaceScreen(
                        new SelectionScreen.SelectionData("SportsCar","Truck",3)),() -> showMainMenu());

        Scene scene = new Scene(screen, 1000, 600);
        stage.setScene(scene);
    }

    public static void main(String[] args) {
        // TODO code application logic here
        launch(args);
    }
}
