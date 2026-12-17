package racinggame.ui;

import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import racinggame.game.Player;
import racinggame.game.RaceManager;
import racinggame.track.Boost;
import racinggame.track.Track;
import racinggame.track.TrackObject;
import racinggame.vehicle.Bike;
import racinggame.vehicle.SportsCar;
import racinggame.vehicle.Truck;
import racinggame.vehicle.Vehicle;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

/**
 *
 * @author Youssef
 */
public class RaceScreen extends BorderPane {

    private static final double CANVAS_WIDTH = 1000;
    private static final double CANVAS_HEIGHT = 500;

    private final Set<KeyCode> pressedKeys = new HashSet<>();
    private final Consumer<String> onFinishCallback;

    private Label player1NameLabel;
    private Label player1LapLabel;
    private Label player1SpeedLabel;
    private Label player1SlipLabel;
    private Label player2NameLabel;
    private Label player2LapLabel;
    private Label player2SpeedLabel;
    private Label player2SlipLabel;
    private Label timerLabel;

    private Canvas gameCanvas;
    private Track track;
    private Player player1;
    private Player player2;
    private RaceManager raceManager;
    private AnimationTimer gameLoop;
    private double gameTime;
    private double countdownRemaining = 3.0;
    private double goBannerRemaining;
    private boolean startSequenceComplete;
    private boolean raceActive;

    public RaceScreen(SelectionScreen.SelectionData data, Consumer<String> onFinish) {
        onFinishCallback = onFinish;
        setStyle("-fx-background-color: #171e27;");
        setupLayout();
        initializeGame(data);
    }

    private void setupLayout() {
        HBox topHud = new HBox(16);
        topHud.setAlignment(Pos.CENTER);
        topHud.setPadding(new Insets(10, 22, 10, 22));
        topHud.setPrefHeight(92);
        topHud.setStyle("-fx-background-color: linear-gradient(to bottom, #171e27, #252a30);"
                + "-fx-border-color: #d8894c; -fx-border-width: 0 0 2 0;");

        VBox player1Card = createPlayerCard("DRIVER 01", "#58d4df", true);
        VBox raceInfo = new VBox(3);
        raceInfo.setAlignment(Pos.CENTER);
        Label circuitLabel = new Label("ANU DESERT RACE  ·  2026");
        circuitLabel.setStyle("-fx-text-fill: #e3a457; -fx-font-size: 11px; -fx-font-weight: bold; -fx-letter-spacing: 2px;");
        timerLabel = new Label("00:00");
        timerLabel.setStyle("-fx-text-fill: #f4f1e8; -fx-font-size: 27px; -fx-font-family: 'Consolas'; -fx-font-weight: bold;");
        raceInfo.getChildren().addAll(circuitLabel, timerLabel);
        HBox.setHgrow(raceInfo, Priority.ALWAYS);

        VBox player2Card = createPlayerCard("DRIVER 02", "#ff9764", false);
        topHud.getChildren().addAll(player1Card, raceInfo, player2Card);
        setTop(topHud);

        gameCanvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
        setCenter(gameCanvas);
    }

    private VBox createPlayerCard(String playerName, String accent, boolean firstPlayer) {
        Label name = new Label(playerName + " · CHOOSING CAR");
        name.setStyle("-fx-text-fill: " + accent + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label lap = new Label("LAP 0 / 3");
        lap.setStyle("-fx-text-fill: #d9e0df; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label speed = new Label("0 km/h");
        speed.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 21px; -fx-font-family: 'Consolas'; -fx-font-weight: bold;");
        Label slip = new Label("OIL!  ·  SLIDING / LOW GRIP");
        slip.setStyle("-fx-text-fill: #ffc55a; -fx-font-size: 10px; -fx-font-weight: bold;");
        slip.setVisible(false);
        slip.setManaged(false);

        HBox stats = new HBox(18, lap, speed);
        stats.setAlignment(firstPlayer ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
        VBox card = new VBox(3, name, stats, slip);
        card.setAlignment(firstPlayer ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
        card.setPadding(new Insets(7, 15, 7, 15));
        card.setPrefWidth(300);
        card.setMinWidth(280);
        card.setStyle("-fx-background-color: rgba(5, 11, 15, 0.76); -fx-background-radius: 8;"
                + "-fx-border-color: " + accent + "; -fx-border-radius: 8; -fx-border-width: 0 0 0 3;");

        if (firstPlayer) {
            player1NameLabel = name;
            player1LapLabel = lap;
            player1SpeedLabel = speed;
            player1SlipLabel = slip;
        } else {
            player2NameLabel = name;
            player2LapLabel = lap;
            player2SpeedLabel = speed;
            player2SlipLabel = slip;
            card.setStyle("-fx-background-color: rgba(5, 11, 15, 0.76); -fx-background-radius: 8;"
                    + "-fx-border-color: " + accent + "; -fx-border-radius: 8; -fx-border-width: 0 3 0 0;");
        }
        return card;
    }

    private void initializeGame(SelectionScreen.SelectionData data) {
        Vehicle v1 = createVehicle(data.player1Vehicle);
        Vehicle v2 = createVehicle(data.player2Vehicle);
        player1 = new Player(data.player1Name, v1);
        player2 = new Player(data.player2Name, v2);
        track = Track.createDefaultTrack();

        v1.setPosition(track.getStartPosition(0).getX(), track.getStartPosition(0).getY());
        v1.setHeading(track.getStartPosition(0).getHeading());
        v2.setPosition(track.getStartPosition(1).getX(), track.getStartPosition(1).getY());
        v2.setHeading(track.getStartPosition(1).getHeading());

        raceManager = new RaceManager(player1, player2, data.laps, track.getTotalCheckpoints());
        player1NameLabel.setText(data.player1Name.toUpperCase() + " · " + v1.getName().toUpperCase());
        player2NameLabel.setText(data.player2Name.toUpperCase() + " · " + v2.getName().toUpperCase());
        updateHud();
        render();
        startGameLoop();
    }

    private Vehicle createVehicle(String type) {
        if ("Bike".equals(type)) return new Bike();
        if ("Truck".equals(type)) return new Truck();
        if ("SportsCar".equals(type) || "Sports Car".equals(type)) return new SportsCar();
        return new SportsCar();
    }

    private void startGameLoop() {
        gameLoop = new AnimationTimer() {
            private long lastUpdate;

            public void handle(long now) {
                if (lastUpdate == 0) {
                    lastUpdate = now;
                    return;
                }

                double dt = Math.min((now - lastUpdate) / 1_000_000_000.0, 0.05);
                lastUpdate = now;

                if (!startSequenceComplete) {
                    countdownRemaining -= dt;
                    if (countdownRemaining <= 0) {
                        countdownRemaining = 0;
                        startSequenceComplete = true;
                        goBannerRemaining = 0.85;
                        raceManager.startRace();
                    }
                    render();
                    return;
                }

                if (goBannerRemaining > 0) {
                    goBannerRemaining = Math.max(0, goBannerRemaining - dt);
                }

                updateInput(dt);
                updateLogic(dt);
                updateHud();
                render();

                if (raceManager.isRaceFinished()) {
                    presentWinner();
                }
            }
        };
        raceActive = true;
        gameLoop.start();
    }

    private void presentWinner() {
        if (!raceActive) return;
        raceActive = false;
        gameLoop.stop();
        Player winner = raceManager.getWinner();
        onFinishCallback.accept(winner == null ? "No winner" : winner.getPlayerName());
    }

    private void updateInput(double dt) {
        handleVehicleInput(player1.getVehicle(), KeyCode.W, KeyCode.S, KeyCode.A, KeyCode.D, dt);
        handleVehicleInput(player2.getVehicle(), KeyCode.UP, KeyCode.DOWN, KeyCode.LEFT, KeyCode.RIGHT, dt);
    }

    private void handleVehicleInput(Vehicle vehicle, KeyCode up, KeyCode down,
                                   KeyCode left, KeyCode right, double dt) {
        if (pressedKeys.contains(up)) vehicle.accelerate(dt);
        else if (pressedKeys.contains(down)) vehicle.brake(dt);
        else vehicle.coast(dt);

        boolean onOil = vehicle.getControlLostTimer() > 0;
        if (pressedKeys.contains(left)) {
            vehicle.turnLeft(dt);
            if (onOil) vehicle.addOilDrift(vehicle.getHandling() * dt * 0.42);
        }
        if (pressedKeys.contains(right)) {
            vehicle.turnRight(dt);
            if (onOil) vehicle.addOilDrift(-vehicle.getHandling() * dt * 0.42);
        }
    }

    private void updateLogic(double dt) {
        gameTime += dt;
        processVehicle(player1, dt);
        processVehicle(player2, dt);
    }

    private void processVehicle(Player player, double dt) {
        if (raceManager.isRaceFinished()) return;

        Vehicle vehicle = player.getVehicle();
        double direction = Math.toRadians(vehicle.getHeading() + vehicle.getOilDriftAngle() - 90);
        vehicle.setPosition(
                vehicle.getX() + Math.cos(direction) * vehicle.getSpeed() * dt,
                vehicle.getY() + Math.sin(direction) * vehicle.getSpeed() * dt);

        if (!track.isOnRoad(vehicle)) vehicle.capOffRoadSpeed();
        vehicle.updateTimers(dt);

        for (TrackObject object : track.getObjects()) {
            if (object.isActive() && object.intersects(vehicle)) {
                object.applyEffect(vehicle);
            }
        }

        if (track.hasReachedCheckpoint(vehicle, player.getCheckpointsPassed())) {
            raceManager.passCheckpoint(player);
        }
    }

    private void updateHud() {
        updatePlayerHud(player1, player1LapLabel, player1SpeedLabel, player1SlipLabel);
        updatePlayerHud(player2, player2LapLabel, player2SpeedLabel, player2SlipLabel);
        timerLabel.setText(String.format("%02d:%02d", (int) gameTime / 60, (int) gameTime % 60));
    }

    private void updatePlayerHud(Player player, Label lapLabel, Label speedLabel, Label slipLabel) {
        int totalLaps = raceManager.getTotalLaps();
        int nextLap = Math.min(player.getCompletedLaps() + 1, totalLaps);
        lapLabel.setText(player.isFinished() ? "FINISHED" : "LAP " + nextLap + " / " + totalLaps);
        speedLabel.setText(String.format("%.0f km/h", Math.abs(player.getVehicle().getSpeed())));
        boolean slipping = player.getVehicle().getControlLostTimer() > 0;
        slipLabel.setVisible(slipping);
        slipLabel.setManaged(slipping);
    }

    private void render() {
        GraphicsContext gc = gameCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
        drawCircuit(gc);

        for (TrackObject object : track.getObjects()) {
            if (object.isActive()) drawObject(gc, object);
        }

        drawVehicle(gc, player1.getVehicle(), "#2498e8", "1");
        drawVehicle(gc, player2.getVehicle(), "#e34b3e", "2");

        if (!startSequenceComplete || goBannerRemaining > 0) {
            drawStartCountdown(gc);
        }
    }

    private void drawStartCountdown(GraphicsContext gc) {
        gc.save();
        gc.setFill(Color.color(0.025, 0.035, 0.05, 0.70));
        gc.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
        gc.setFill(Color.color(0.07, 0.09, 0.12, 0.96));
        gc.fillRoundRect(374, 82, 252, 336, 22, 22);
        gc.setStroke(Color.color(0.85, 0.54, 0.30, 0.88));
        gc.setLineWidth(2);
        gc.strokeRoundRect(374, 82, 252, 336, 22, 22);

        gc.setFill(Color.web("#e3a457"));
        gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 13));
        gc.fillText("ANU DESERT GP  ·  2026", 424, 126);

        gc.setStroke(Color.color(0.89, 0.57, 0.33, 0.36));
        gc.setLineWidth(3);
        gc.strokeOval(414, 148, 172, 172);
        gc.setStroke(Color.color(0.89, 0.57, 0.33, 0.82));
        gc.setLineWidth(4);
        gc.strokeArc(414, 148, 172, 172, 90, startSequenceComplete ? 300 : 360 - (countdownRemaining / 3.0) * 360,
                javafx.scene.shape.ArcType.OPEN);

        gc.setFill(Color.web("#f5ead5"));
        gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BLACK, 112));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.fillText(startSequenceComplete ? "GO!" : Integer.toString(Math.max(1, (int) Math.ceil(countdownRemaining))),
                500, 263);
        gc.setFill(Color.web("#c9b7a0"));
        gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 12));
        gc.fillText(startSequenceComplete ? "LIGHT IT UP" : "GET READY", 500, 292);
        gc.setFill(Color.web("#929ba0"));
        gc.setFont(javafx.scene.text.Font.font("Arial", 10));
        gc.fillText("P1  WASD     ·     P2  ARROWS", 500, 380);
        gc.restore();
    }

    private void drawCircuit(GraphicsContext gc) {
        Track.Zone outer = track.getOuter();
        Track.Zone infield = track.getInfield();
        double outerArc = outer.getCornerRadius() * 2;
        double innerArc = infield.getCornerRadius() * 2;

        gc.setFill(new LinearGradient(0, 0, 0, CANVAS_HEIGHT, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#c58b50")), new Stop(0.48, Color.web("#a77445")),
                new Stop(1, Color.web("#72533d"))));
        gc.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
        drawDesertTerrain(gc);

        gc.setFill(Color.web("#201e20"));
        gc.fillRoundRect(outer.getX() - 8, outer.getY() - 8,
                outer.getWidth() + 16, outer.getHeight() + 16, outerArc + 16, outerArc + 16);
        gc.setFill(new LinearGradient(0, outer.getY(), 0, outer.getY() + outer.getHeight(), false,
                CycleMethod.NO_CYCLE, new Stop(0, Color.web("#4a4b4c")),
                new Stop(0.48, Color.web("#373a3e")), new Stop(1, Color.web("#292d33"))));
        gc.fillRoundRect(outer.getX(), outer.getY(), outer.getWidth(), outer.getHeight(), outerArc, outerArc);
        drawAsphaltTexture(gc);

        gc.setFill(new LinearGradient(0, infield.getY(), 0, infield.getY() + infield.getHeight(), false,
                CycleMethod.NO_CYCLE, new Stop(0, Color.web("#d4a66b")),
                new Stop(0.55, Color.web("#bd8951")), new Stop(1, Color.web("#946740"))));
        gc.fillRoundRect(infield.getX(), infield.getY(), infield.getWidth(), infield.getHeight(), innerArc, innerArc);
        drawInfield(gc, infield);

        drawKerbs(gc, outer.getX() + 7, outer.getY() + 7,
                outer.getWidth() - 14, outer.getHeight() - 14, outerArc - 14);
        drawKerbs(gc, infield.getX(), infield.getY(),
                infield.getWidth(), infield.getHeight(), innerArc);

        gc.setLineDashes();
        gc.setLineWidth(2);
        gc.setStroke(Color.color(0.91, 0.93, 0.88, 0.82));
        gc.strokeRoundRect(outer.getX() + 17, outer.getY() + 17,
                outer.getWidth() - 34, outer.getHeight() - 34, outerArc - 34, outerArc - 34);
        gc.strokeRoundRect(infield.getX() + 11, infield.getY() + 11,
                infield.getWidth() - 22, infield.getHeight() - 22, innerArc - 22, innerArc - 22);

        drawFinishLine(gc);
        drawTracksideDetails(gc);
        gc.setLineDashes();
    }

    private void drawDesertTerrain(GraphicsContext gc) {
        for (int i = 0; i < 34; i++) {
            double x = (i * 211 + 29) % (int) CANVAS_WIDTH - 110;
            double y = (i * 97 + 11) % (int) CANVAS_HEIGHT - 30;
            double width = 170 + (i % 5) * 43;
            double height = 34 + (i % 4) * 15;
            Color duneShade = i % 2 == 0 ? Color.web("#f0c384") : Color.web("#714c36");
            gc.setFill(Color.color(duneShade.getRed(), duneShade.getGreen(), duneShade.getBlue(), 0.10));
            gc.fillOval(x, y, width, height);
        }

        gc.setStroke(Color.color(1, 0.78, 0.49, 0.28));
        gc.setLineWidth(1.5);
        for (int i = 0; i < 13; i++) {
            double x = -140 + i * 101;
            double y = 70 + (i % 4) * 102;
            gc.strokeOval(x, y, 270, 72);
        }

        gc.setStroke(Color.color(0.27, 0.18, 0.14, 0.2));
        gc.setLineWidth(2);
        for (int i = 0; i < 10; i++) {
            double x = -90 + i * 126;
            double y = 42 + (i % 3) * 133;
            gc.strokeOval(x, y, 220, 60);
        }
    }

    private void drawAsphaltTexture(GraphicsContext gc) {
        for (int i = 0; i < 460; i++) {
            double x = 58 + (i * 137 + 29) % 884;
            double y = 32 + (i * 83 + 11) % 436;
            if (!track.isOnRoad(x, y)) continue;
            gc.setFill(Color.color(0.92, 0.79, 0.64, i % 4 == 0 ? 0.09 : 0.045));
            gc.fillOval(x, y, 1 + i % 2, 1 + i % 2);
        }
    }

    private void drawInfield(GraphicsContext gc, Track.Zone infield) {
        gc.save();
        gc.setLineWidth(2);
        for (int i = 0; i < 7; i++) {
            double y = 163 + i * 27;
            gc.setStroke(Color.color(i % 2 == 0 ? 0.98 : 0.40,
                    i % 2 == 0 ? 0.78 : 0.25, 0.52, 0.25));
            gc.beginPath();
            gc.moveTo(infield.getX() + 30, y + (i % 2) * 4);
            gc.quadraticCurveTo(500, y - 20 + i * 3, infield.getX() + infield.getWidth() - 30, y + 8);
            gc.stroke();
        }

        drawRock(gc, 228, 183, 62, 33);
        drawRock(gc, 696, 289, 70, 38);

        gc.setFill(Color.color(0.08, 0.10, 0.13, 0.78));
        gc.fillRoundRect(350, 195, 300, 105, 12, 12);
        gc.setFill(Color.web("#697078"));
        gc.fillRect(363, 207, 274, 12);
        gc.setFill(Color.web("#30363d"));
        gc.fillRoundRect(370, 222, 260, 64, 7, 7);
        gc.setStroke(Color.web("#d8894c"));
        gc.setLineWidth(2);
        gc.strokeRoundRect(370, 222, 260, 64, 7, 7);

        gc.setFill(Color.web("#f2d6aa"));
        gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BLACK, 34));
        gc.fillText("ANU", 458, 260);
        gc.setFill(Color.web("#e5a15d"));
        gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 10));
        gc.fillText("DESERT GP  /  2026", 437, 277);
        gc.restore();
    }

    private void drawRock(GraphicsContext gc, double x, double y, double width, double height) {
        gc.setFill(Color.color(0.26, 0.17, 0.13, 0.38));
        gc.fillOval(x - 4, y + height * 0.65, width + 12, height * 0.42);
        gc.setFill(Color.web("#80573c"));
        gc.fillPolygon(new double[]{x, x + width * 0.18, x + width * 0.56, x + width, x + width * 0.88, x + width * 0.2},
                new double[]{y + height, y + height * 0.2, y, y + height * 0.3, y + height, y + height * 0.9}, 6);
        gc.setStroke(Color.color(0.97, 0.74, 0.48, 0.36));
        gc.setLineWidth(1);
        gc.strokeLine(x + width * 0.2, y + height * 0.45, x + width * 0.55, y + height * 0.16);
        gc.strokeLine(x + width * 0.55, y + height * 0.16, x + width * 0.8, y + height * 0.48);
    }

    private void drawKerbs(GraphicsContext gc, double x, double y, double width, double height, double arc) {
        gc.setLineWidth(12);
        gc.setLineDashes(22, 22);
        gc.setStroke(Color.web("#d74a43"));
        gc.strokeRoundRect(x, y, width, height, arc, arc);
        gc.setLineDashes(11, 33);
        gc.setStroke(Color.web("#f1eadb"));
        gc.strokeRoundRect(x, y, width, height, arc, arc);
        gc.setLineDashes();
    }

    private void drawFinishLine(GraphicsContext gc) {
        double x = 491;
        double y = track.getFinishLine().getY();
        double height = track.getFinishLine().getHeight();
        gc.setFill(Color.web("#121516"));
        gc.fillRect(x - 2, y, 18, height);
        int rows = (int) (height / 12);
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < 2; column++) {
                gc.setFill((row + column) % 2 == 0 ? Color.WHITE : Color.web("#17191a"));
                gc.fillRect(x + column * 7, y + row * 12, 7, 12);
            }
        }
        gc.setFill(Color.color(0.98, 0.94, 0.81, 0.88));
        gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 10));
        gc.fillText("START / FINISH", 506, y + 20);
    }

    private void drawTracksideDetails(GraphicsContext gc) {
        gc.setFill(Color.color(0.08, 0.10, 0.12, 0.9));
        gc.fillRoundRect(365, 2, 270, 15, 6, 6);
        gc.setFill(Color.web("#f1d9b4"));
        gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 9));
        gc.fillText("ANU DESERT GP  ·  2026", 435, 13);
        gc.setFill(Color.color(0.08, 0.10, 0.12, 0.9));
        gc.fillRoundRect(26, 236, 25, 34, 5, 5);
        gc.fillRoundRect(949, 236, 25, 34, 5, 5);
        gc.setFill(Color.web("#e2a15d"));
        gc.fillRect(30, 242, 17, 3);
        gc.fillRect(953, 242, 17, 3);
        gc.setFill(Color.web("#e4ded2"));
        gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 8));
        gc.fillText("ANU", 31, 258);
        gc.fillText("ANU", 954, 258);
    }

    private void drawObject(GraphicsContext gc, TrackObject object) {
        double x = object.getX();
        double y = object.getY();
        double w = object.getWidth();
        double h = object.getHeight();

        if ("OilSpill".equals(object.getType())) {
            gc.setFill(Color.color(0.03, 0.03, 0.04, 0.48));
            gc.fillOval(x - 4, y + h * 0.62, w + 9, h * 0.28);
            gc.setFill(new LinearGradient(x, y, x + w, y + h, false, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#11161b")), new Stop(0.48, Color.web("#272a2c")),
                    new Stop(1, Color.web("#090b0e"))));
            gc.fillOval(x + 1, y + h * 0.12, w * 0.76, h * 0.72);
            gc.fillOval(x + w * 0.28, y + h * 0.06, w * 0.68, h * 0.76);
            gc.setFill(Color.color(0.78, 0.66, 0.55, 0.23));
            gc.fillOval(x + w * 0.18, y + h * 0.25, w * 0.43, h * 0.13);
            gc.setStroke(Color.color(0.81, 0.56, 0.36, 0.38));
            gc.setLineWidth(1.4);
            gc.strokeLine(x + w * 0.2, y + h * 0.63, x + w * 0.56, y + h * 0.43);
            gc.strokeLine(x + w * 0.48, y + h * 0.76, x + w * 0.81, y + h * 0.58);
            return;
        }

        if ("Boost".equals(object.getType())) {
            Boost boost = (Boost) object;
            gc.save();
            gc.translate(x + w / 2, y + h / 2);
            gc.rotate(boost.getDirectionDegrees());
            gc.setFill(Color.color(0.02, 0.03, 0.05, 0.55));
            gc.fillRoundRect(-w / 2 - 2, -h / 2 + 3, w + 4, h, 8, 8);
            gc.setFill(new LinearGradient(-w / 2, -h / 2, w / 2, h / 2, false, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#e9b55c")), new Stop(0.48, Color.web("#bf6737")),
                    new Stop(1, Color.web("#713d32"))));
            gc.fillRoundRect(-w / 2, -h / 2, w, h, 8, 8);
            gc.setStroke(Color.color(1, 0.89, 0.69, 0.78));
            gc.setLineWidth(1.5);
            gc.strokeRoundRect(-w / 2 + 2, -h / 2 + 2, w - 4, h - 4, 6, 6);
            gc.setFill(Color.web("#fff1d2"));
            double arrowSize = Math.min(7, h * 0.22);
            for (int arrow = -1; arrow <= 1; arrow++) {
                double ax = arrow * w * 0.23;
                gc.fillPolygon(new double[]{ax - arrowSize * 0.65, ax + arrowSize,
                                ax - arrowSize * 0.65},
                        new double[]{-arrowSize, 0, arrowSize}, 3);
            }
            gc.restore();
            return;
        }

        gc.setFill(Color.color(0.02, 0.03, 0.04, 0.5));
        gc.fillOval(x - 2, y + h * 0.68, w + 5, h * 0.28);
        gc.setFill(Color.web("#15191d"));
        gc.fillOval(x + w * 0.08, y + h * 0.61, w * 0.84, h * 0.32);
        gc.setStroke(Color.web("#55585a"));
        gc.setLineWidth(2);
        gc.strokeOval(x + w * 0.18, y + h * 0.66, w * 0.64, h * 0.2);
        gc.setFill(Color.web("#d36c38"));
        gc.fillPolygon(new double[]{x + w * 0.5, x + w * 0.25, x + w * 0.34, x + w * 0.66, x + w * 0.75},
                new double[]{y + 2, y + h * 0.74, y + h * 0.88, y + h * 0.88, y + h * 0.74}, 5);
        gc.setFill(Color.web("#fff0d6"));
        gc.fillPolygon(new double[]{x + w * 0.35, x + w * 0.65, x + w * 0.62, x + w * 0.38},
                new double[]{y + h * 0.43, y + h * 0.43, y + h * 0.55, y + h * 0.55}, 4);
        gc.setFill(Color.web("#f3b44c"));
        gc.fillOval(x + w * 0.44, y + 2, w * 0.12, h * 0.12);
    }

    private void drawVehicle(GraphicsContext gc, Vehicle vehicle, String bodyColor, String number) {
        gc.save();
        gc.translate(vehicle.getX(), vehicle.getY());
        // Vehicle headings use 0=up and 90=right; the artwork's nose points up.
        gc.rotate(vehicle.getHeading());

        if (vehicle.getControlLostTimer() > 0 || Math.abs(vehicle.getOilDriftAngle()) > 1) {
            double trailSkew = Math.max(-10, Math.min(10, vehicle.getOilDriftAngle() * 0.28));
            gc.setStroke(Color.color(0.035, 0.04, 0.05, 0.72));
            gc.setLineWidth(3.2);
            gc.strokeLine(-8, 14, -8 + trailSkew, 37);
            gc.strokeLine(8, 14, 8 + trailSkew, 37);
            gc.setFill(Color.color(0.9, 0.46, 0.23, 0.5));
            gc.fillOval(-12 + trailSkew, 27, 4, 3);
            gc.fillOval(9 + trailSkew, 31, 3, 3);
        }

        if (vehicle instanceof SportsCar) drawSportsCar(gc, bodyColor, number);
        else if (vehicle instanceof Truck) drawTruck(gc, bodyColor, number);
        else drawBike(gc, bodyColor, number);

        if (vehicle.getBoostTimer() > 0) {
            gc.setStroke(Color.color(0.42, 1, 0.84, 0.84));
            gc.setLineWidth(2);
            gc.strokeRoundRect(-17, -29, 34, 58, 12, 12);
        }
        gc.restore();
    }

    private void drawSportsCar(GraphicsContext gc, String bodyColor, String number) {
        Color paint = Color.web(bodyColor);
        drawCarShadow(gc, 25, 46);
        drawWheels(gc, 12, 15);

        gc.setFill(Color.web("#111719"));
        gc.fillRoundRect(-11, -24, 22, 48, 10, 10);
        gc.setFill(new LinearGradient(-11, -22, 11, 20, false, CycleMethod.NO_CYCLE,
                new Stop(0, paint.brighter()), new Stop(0.5, paint), new Stop(1, paint.darker())));
        gc.fillRoundRect(-10, -23, 20, 46, 9, 9);

        gc.setFill(Color.web("#a9c5cc"));
        gc.fillPolygon(new double[]{-7, -5, 5, 7}, new double[]{-15, -8, -8, -15}, 4);
        gc.setFill(Color.web("#102532"));
        gc.fillPolygon(new double[]{-6, -5, 5, 6}, new double[]{-13, -8, -8, -13}, 4);
        gc.setFill(Color.web("#193342"));
        gc.fillRoundRect(-6.7, -5, 13.4, 13, 4, 4);
        gc.setStroke(Color.color(0.86, 0.94, 1, 0.46));
        gc.setLineWidth(1);
        gc.strokeLine(0, -5, 0, 8);

        gc.setFill(Color.web("#fff1be"));
        gc.fillRoundRect(-8, -21, 5, 3, 2, 2);
        gc.fillRoundRect(3, -21, 5, 3, 2, 2);
        gc.setFill(Color.web("#ff514b"));
        gc.fillRoundRect(-8, 19, 5, 2, 2, 2);
        gc.fillRoundRect(3, 19, 5, 2, 2, 2);
        gc.setFill(paint.darker());
        gc.fillRoundRect(-8, 13, 16, 2, 2, 2);
        drawRoofNumber(gc, number, paint);
    }

    private void drawWheels(GraphicsContext gc, double x, double y) {
        gc.setFill(Color.web("#0b0d0f"));
        gc.fillRoundRect(-x - 2, -y, 6, 12, 2, 2);
        gc.fillRoundRect(x - 4, -y, 6, 12, 2, 2);
        gc.fillRoundRect(-x - 2, y - 12, 6, 12, 2, 2);
        gc.fillRoundRect(x - 4, y - 12, 6, 12, 2, 2);
        gc.setFill(Color.web("#6a7171"));
        gc.fillOval(-x - 0.6, -y + 4, 3, 3);
        gc.fillOval(x - 2.6, -y + 4, 3, 3);
        gc.fillOval(-x - 0.6, y - 8, 3, 3);
        gc.fillOval(x - 2.6, y - 8, 3, 3);
    }

    private void drawCarShadow(GraphicsContext gc, double width, double length) {
        gc.setFill(Color.color(0.02, 0.03, 0.03, 0.43));
        gc.fillRoundRect(-width / 2, -length / 2 + 3, width, length, 13, 13);
    }

    private void drawRoofNumber(GraphicsContext gc, String number, Color accent) {
        gc.setFill(Color.color(0.96, 0.96, 0.91, 0.9));
        gc.fillOval(-4, 0, 8, 8);
        gc.setFill(accent.darker());
        gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 7));
        gc.fillText(number, -1.9, 6.2);
    }

    private void drawTruck(GraphicsContext gc, String bodyColor, String number) {
        Color paint = Color.web(bodyColor);
        drawCarShadow(gc, 32, 54);
        gc.setFill(Color.web("#101415"));
        gc.fillRoundRect(-14, -4, 28, 32, 4, 4);
        gc.setFill(new LinearGradient(-14, -4, 14, 24, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#e7e4d7")), new Stop(0.5, Color.web("#b8c3c1")),
                new Stop(1, Color.web("#778583"))));
        gc.fillRoundRect(-13, -5, 26, 31, 3, 3);
        gc.setStroke(Color.web("#687573"));
        gc.setLineWidth(1);
        gc.strokeLine(-10, 1, 10, 1);
        gc.strokeLine(-10, 7, 10, 7);
        gc.strokeLine(-10, 13, 10, 13);
        gc.strokeLine(-10, 19, 10, 19);

        gc.setFill(Color.web("#101415"));
        gc.fillRoundRect(-16, -27, 32, 23, 5, 5);
        gc.setFill(new LinearGradient(-15, -26, 15, -5, false, CycleMethod.NO_CYCLE,
                new Stop(0, paint.brighter()), new Stop(1, paint.darker())));
        gc.fillRoundRect(-15, -26, 30, 21, 4, 4);
        gc.setFill(Color.web("#182b35"));
        gc.fillRoundRect(-10, -23, 20, 7, 3, 3);
        gc.setFill(Color.web("#fff1be"));
        gc.fillRoundRect(-12, -27, 6, 3, 2, 2);
        gc.fillRoundRect(6, -27, 6, 3, 2, 2);

        gc.setFill(Color.web("#111416"));
        gc.fillRoundRect(-17, -18, 5, 11, 2, 2);
        gc.fillRoundRect(12, -18, 5, 11, 2, 2);
        gc.fillRoundRect(-17, 13, 5, 11, 2, 2);
        gc.fillRoundRect(12, 13, 5, 11, 2, 2);
        gc.setFill(Color.web("#f34e45"));
        gc.fillRoundRect(-11, 23, 5, 2, 2, 2);
        gc.fillRoundRect(6, 23, 5, 2, 2, 2);
        drawRoofNumber(gc, number, paint);
    }

    private void drawBike(GraphicsContext gc, String bodyColor, String number) {
        Color paint = Color.web(bodyColor);
        gc.setFill(Color.color(0.02, 0.03, 0.03, 0.4));
        gc.fillOval(-8, -20, 16, 45);

        gc.setFill(Color.web("#0c0e10"));
        gc.fillRoundRect(-4, -23, 8, 12, 4, 4);
        gc.fillRoundRect(-4, 11, 8, 13, 4, 4);
        gc.setStroke(Color.web("#77807e"));
        gc.setLineWidth(2);
        gc.strokeLine(0, -12, 0, 12);
        gc.strokeLine(-7, -13, 7, -13);

        gc.setFill(paint.darker());
        gc.fillPolygon(new double[]{0, -8, -6, 0, 6, 8},
                new double[]{-21, -11, 2, 10, 2, -11}, 6);
        gc.setFill(new LinearGradient(-7, -18, 7, 4, false, CycleMethod.NO_CYCLE,
                new Stop(0, paint.brighter()), new Stop(1, paint)));
        gc.fillPolygon(new double[]{0, -6, -5, 0, 5, 6},
                new double[]{-19, -10, 1, 8, 1, -10}, 6);

        gc.setFill(Color.web("#202c30"));
        gc.fillOval(-5, -10, 10, 13);
        gc.setFill(Color.web("#f0e1c6"));
        gc.fillOval(-4.2, -17, 8.4, 8.4);
        gc.setFill(Color.web("#272e31"));
        gc.fillOval(-4.8, -19, 9.6, 6.6);
        gc.setFill(Color.web("#fff0b7"));
        gc.fillOval(-2, -20, 4, 2.3);
        gc.setFill(Color.web("#ff534a"));
        gc.fillOval(-2, 6, 4, 2.3);
        drawRoofNumber(gc, number, paint);
    }

    public void handleKeyPressed(KeyCode code) {
        pressedKeys.add(code);
    }

    public void handleKeyReleased(KeyCode code) {
        pressedKeys.remove(code);
    }

    public void stop() {
        raceActive = false;
        pressedKeys.clear();
        if (gameLoop != null) gameLoop.stop();
    }
}
