

package racinggame.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
/**
 *
 * @author Youssef
 */
public class WinnerScreen extends VBox {

    public WinnerScreen(String winner, Runnable onRestart, Runnable onMainMenu) {
        setAlignment(Pos.CENTER);
        setSpacing(18);
        setPadding(new Insets(40));
        setStyle("-fx-background-color: linear-gradient(to bottom right, #171e27, #292a2c 56%, #5b3d2c);");

        Label flag = new Label("ANU DESERT GP  /  2026");
        flag.setStyle("-fx-text-fill: #e3a457; -fx-font-size: 13px; -fx-font-weight: bold; -fx-letter-spacing: 3px;");

        Label title = new Label("RACE COMPLETE");
        title.setStyle("-fx-text-fill: #f4ead7; -fx-font-size: 40px; -fx-font-weight: bold;");

        Label trophy = new Label("🏆");
        trophy.setStyle("-fx-font-size: 68px;");

        Label championLabel = new Label("CHAMPION");
        championLabel.setStyle("-fx-text-fill: #c1b5a4; -fx-font-size: 13px; -fx-font-weight: bold; -fx-letter-spacing: 4px;");

        Label winnerLabel = new Label(winner == null ? "Race winner" : winner.toUpperCase());
        winnerLabel.setStyle("-fx-text-fill: #e3a457; -fx-font-size: 31px; -fx-font-weight: bold;");

        VBox resultCard = new VBox(8, trophy, championLabel, winnerLabel);
        resultCard.setAlignment(Pos.CENTER);
        resultCard.setPadding(new Insets(22, 60, 26, 60));
        resultCard.setStyle("-fx-background-color: rgba(5, 13, 17, 0.72); -fx-background-radius: 18;"
                + "-fx-border-color: rgba(227, 164, 87, 0.55); -fx-border-radius: 18; -fx-border-width: 1;");

        Button restartButton = createButton("RACE AGAIN", "#c87339");
        Button menuButton = createButton("MAIN MENU", "#34434b");
        restartButton.setOnAction(event -> onRestart.run());
        menuButton.setOnAction(event -> onMainMenu.run());

        HBox actions = new HBox(14, restartButton, menuButton);
        actions.setAlignment(Pos.CENTER);
        getChildren().addAll(flag, title, resultCard, actions);
    }

    private Button createButton(String text, String color) {
        Button button = new Button(text);
        button.setPrefWidth(205);
        button.setPrefHeight(48);
        button.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;"
                + "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 9;");
        button.setOnMouseEntered(event -> button.setStyle("-fx-background-color: derive(" + color + ", 15%);"
                + "-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 9;"));
        button.setOnMouseExited(event -> button.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;"
                + "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 9;"));
        return button;
    }
}
