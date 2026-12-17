package racinggame.ui;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;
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
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import racinggame.game.Player;
import racinggame.game.RaceManager;
import racinggame.track.Boost;
import racinggame.track.CheckPoint;
import racinggame.track.Track;
import racinggame.track.TrackObject;
import racinggame.vehicle.Bike;
import racinggame.vehicle.SportsCar;
import racinggame.vehicle.Truck;
import racinggame.vehicle.Vehicle;

public class RaceScreen extends BorderPane {

    private static final double WIDTH = 1000;
    private static final double HEIGHT = 500;

    private final Set<KeyCode> pressedKeys = new HashSet<>();
    private final Set<TrackObject> contacts1 = new HashSet<>();
    private final Set<TrackObject> contacts2 = new HashSet<>();
    private final Consumer<String> onFinish;

    private Label name1;
    private Label lap1;
    private Label speed1;
    private Label slip1;
    private Label name2;
    private Label lap2;
    private Label speed2;
    private Label slip2;
    private Label timerLabel;

    private Canvas canvas;
    private Track track;
    private Player player1;
    private Player player2;
    private RaceManager raceManager;
    private AnimationTimer loop;

    private double gameTime;
    private double countdown = 3;
    private double goBanner;
    private boolean raceStarted;
    private boolean running;
    private boolean showCheckpoints;

    public RaceScreen(
            SelectionScreen.SelectionData data,
            Consumer<String> onFinish) {
        this.onFinish = onFinish;
        setStyle("-fx-background-color: #111820;");
        buildLayout();
        initializeRace(data);
    }

    private void buildLayout() {
        HBox hud = new HBox(18);
        hud.setAlignment(Pos.CENTER);
        hud.setPadding(new Insets(9, 20, 9, 20));
        hud.setPrefHeight(92);
        hud.setStyle("-fx-background-color: linear-gradient(to bottom, #111820, #1B2730);"
                + "-fx-border-color: rgba(255,255,255,0.10);"
                + "-fx-border-width: 0 0 1 0;");

        VBox firstCard = createRacerHud("RACER 01", "#55D8C8", true);

        VBox raceInfo = new VBox(3);
        raceInfo.setAlignment(Pos.CENTER);

        Label event = new Label("ANU  ·  DESERT CIRCUIT");
        event.setStyle("-fx-text-fill: #D5B28C;"
                + "-fx-font-size: 10px; -fx-font-weight: bold;");

        timerLabel = new Label("00:00");
        timerLabel.setStyle("-fx-text-fill: #FFF8EA;"
                + "-fx-font-size: 25px;"
                + "-fx-font-family: 'Consolas';"
                + "-fx-font-weight: bold;");

        raceInfo.getChildren().addAll(event, timerLabel);
        HBox.setHgrow(raceInfo, Priority.ALWAYS);

        VBox secondCard = createRacerHud("RACER 02", "#FF9A68", false);
        hud.getChildren().addAll(firstCard, raceInfo, secondCard);
        setTop(hud);

        canvas = new Canvas(WIDTH, HEIGHT);
        setCenter(canvas);
    }

    private VBox createRacerHud(
            String title, String accent, boolean firstPlayer) {
        Label name = new Label(title);
        name.setStyle("-fx-text-fill: " + accent
                + "; -fx-font-size: 11px; -fx-font-weight: bold;");

        Label lap = new Label("LAP 0 / 3");
        lap.setStyle("-fx-text-fill: #DCE3E6;"
                + " -fx-font-size: 11px; -fx-font-weight: bold;");

        Label speed = new Label("0 km/h");
        speed.setStyle("-fx-text-fill: #FFF8EA;"
                + " -fx-font-size: 20px;"
                + " -fx-font-family: 'Consolas';"
                + " -fx-font-weight: bold;");

        Label slip = new Label("LOW GRIP");
        slip.setStyle("-fx-text-fill: #FFD27A;"
                + " -fx-font-size: 9px; -fx-font-weight: bold;");
        slip.setVisible(false);
        slip.setManaged(false);

        HBox stats = new HBox(14, lap, speed);
        stats.setAlignment(firstPlayer ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);

        VBox card = new VBox(3, name, stats, slip);
        card.setAlignment(firstPlayer ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
        card.setPadding(new Insets(7, 13, 7, 13));
        card.setPrefWidth(310);
        card.setStyle("-fx-background-color: rgba(8,14,19,0.70);"
                + "-fx-background-radius: 8;"
                + "-fx-border-color: " + accent + ";"
                + "-fx-border-radius: 8;"
                + "-fx-border-width: 0 0 0 3;");

        if (firstPlayer) {
            name1 = name;
            lap1 = lap;
            speed1 = speed;
            slip1 = slip;
        } else {
            name2 = name;
            lap2 = lap;
            speed2 = speed;
            slip2 = slip;
            card.setStyle("-fx-background-color: rgba(8,14,19,0.70);"
                    + "-fx-background-radius: 8;"
                    + "-fx-border-color: " + accent + ";"
                    + "-fx-border-radius: 8;"
                    + "-fx-border-width: 0 3 0 0;");
        }

        return card;
    }

    private void initializeRace(SelectionScreen.SelectionData data) {
        Vehicle vehicle1 = createVehicle(data.player1Vehicle);
        Vehicle vehicle2 = createVehicle(data.player2Vehicle);

        player1 = new Player(data.player1Name, vehicle1);
        player2 = new Player(data.player2Name, vehicle2);
        track = Track.createDefaultTrack();

        Track.StartPosition start1 = track.getStartPosition(0);
        Track.StartPosition start2 = track.getStartPosition(1);
        vehicle1.setPosition(start1.getX(), start1.getY());
        vehicle1.setHeading(start1.getHeading());
        vehicle2.setPosition(start2.getX(), start2.getY());
        vehicle2.setHeading(start2.getHeading());

        raceManager = new RaceManager(
                player1, player2, data.laps, track.getTotalCheckpoints());

        name1.setText(data.player1Name.toUpperCase()
                + "  ·  " + vehicle1.getName().toUpperCase());
        name2.setText(data.player2Name.toUpperCase()
                + "  ·  " + vehicle2.getName().toUpperCase());

        updateHud();
        render();
        startLoop();
    }

    private Vehicle createVehicle(String type) {
        if ("Bike".equals(type)) return new Bike();
        if ("Truck".equals(type)) return new Truck();
        return new SportsCar();
    }

    private void startLoop() {
        loop = new AnimationTimer() {
            private long lastFrame;

            @Override
            public void handle(long now) {
                if (lastFrame == 0) {
                    lastFrame = now;
                    return;
                }

                double dt = Math.min((now - lastFrame) / 1_000_000_000.0, 0.05);
                lastFrame = now;

                if (!raceStarted) {
                    countdown -= dt;
                    if (countdown <= 0) {
                        countdown = 0;
                        raceStarted = true;
                        goBanner = 0.8;
                        raceManager.startRace();
                    }
                    render();
                    return;
                }

                goBanner = Math.max(0, goBanner - dt);
                updateInput(dt);
                updateRace(dt);
                updateHud();
                render();

                if (raceManager.isRaceFinished()) {
                    finishRace();
                }
            }
        };

        running = true;
        loop.start();
    }

    private void updateInput(double dt) {
        updateVehicleInput(
                player1.getVehicle(), KeyCode.W, KeyCode.S,
                KeyCode.A, KeyCode.D, dt);
        updateVehicleInput(
                player2.getVehicle(), KeyCode.UP, KeyCode.DOWN,
                KeyCode.LEFT, KeyCode.RIGHT, dt);
    }

    private void updateVehicleInput(
            Vehicle vehicle,
            KeyCode accelerate,
            KeyCode brake,
            KeyCode left,
            KeyCode right,
            double dt) {
        if (pressedKeys.contains(accelerate)) {
            vehicle.accelerate(dt);
        } else if (pressedKeys.contains(brake)) {
            vehicle.brake(dt);
        } else {
            vehicle.coast(dt);
        }

        boolean onOil = vehicle.getControlLostTimer() > 0;

        if (pressedKeys.contains(left)) {
            vehicle.turnLeft(dt);
            if (onOil) {
                vehicle.addOilDrift(vehicle.getHandling() * dt * 0.30);
            }
        }
        if (pressedKeys.contains(right)) {
            vehicle.turnRight(dt);
            if (onOil) {
                vehicle.addOilDrift(-vehicle.getHandling() * dt * 0.30);
            }
        }
    }

    private void updateRace(double dt) {
        gameTime += dt;
        updateVehicle(player1, contacts1, dt);
        updateVehicle(player2, contacts2, dt);
    }

    private void updateVehicle(
            Player player, Set<TrackObject> previousContacts, double dt) {
        if (raceManager.isRaceFinished()) return;

        Vehicle vehicle = player.getVehicle();
        double direction = Math.toRadians(
                vehicle.getHeading() + vehicle.getOilDriftAngle() - 90);

        vehicle.setPosition(
                vehicle.getX() + Math.cos(direction) * vehicle.getSpeed() * dt,
                vehicle.getY() + Math.sin(direction) * vehicle.getSpeed() * dt);

        if (!track.isOnRoad(vehicle)) {
            vehicle.applyOffRoadDrag(dt);
        }

        vehicle.updateTimers(dt);

        Set<TrackObject> currentContacts = new HashSet<>();
        for (TrackObject object : track.getObjects()) {
            if (!object.isActive() || !object.intersects(vehicle)) {
                continue;
            }

            currentContacts.add(object);
            if (!previousContacts.contains(object)) {
                object.applyEffect(vehicle);
            }
        }

        previousContacts.retainAll(currentContacts);
        previousContacts.addAll(currentContacts);

        if (track.hasReachedCheckpoint(
                vehicle, player.getCheckpointsPassed())) {
            raceManager.passCheckpoint(player);
        }
    }

    private void updateHud() {
        updatePlayerHud(player1, lap1, speed1, slip1);
        updatePlayerHud(player2, lap2, speed2, slip2);

        timerLabel.setText(String.format(
                "%02d:%02d", (int) gameTime / 60, (int) gameTime % 60));
    }

    private void updatePlayerHud(
            Player player, Label lap, Label speed, Label slip) {
        int totalLaps = raceManager.getTotalLaps();
        int nextLap = Math.min(player.getCompletedLaps() + 1, totalLaps);

        lap.setText(player.isFinished()
                ? "FINISHED"
                : "LAP " + nextLap + " / " + totalLaps);

        speed.setText(String.format(
                "%.0f km/h", Math.abs(player.getVehicle().getSpeed())));

        boolean sliding = player.getVehicle().getControlLostTimer() > 0;
        slip.setVisible(sliding);
        slip.setManaged(sliding);
    }

    private void render() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, WIDTH, HEIGHT);

        drawCircuit(gc);

        for (TrackObject object : track.getObjects()) {
            if (object.isActive()) {
                drawTrackObject(gc, object);
            }
        }

        drawVehicle(gc, player1.getVehicle(), "#29A8EE", "1");
        drawVehicle(gc, player2.getVehicle(), "#EB594A", "2");

        if (showCheckpoints) {
            drawCheckpoints(gc);
        }

        if (!raceStarted || goBanner > 0) {
            drawCountdown(gc);
        }
    }

    private void drawCircuit(GraphicsContext gc) {
        Track.Zone outer = track.getOuter();
        Track.Zone inner = track.getInfield();
        double outerArc = outer.getCornerRadius() * 2;
        double innerArc = inner.getCornerRadius() * 2;

        gc.setFill(new LinearGradient(
                0, 0, 0, HEIGHT, false,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#C88B51")),
                new Stop(1, Color.web("#84543B"))));
        gc.fillRect(0, 0, WIDTH, HEIGHT);

        for (int i = 0; i < 24; i++) {
            double x = (i * 197 + 31) % 1060 - 30;
            double y = (i * 83 + 19) % 530 - 20;
            gc.setFill(Color.color(0.97, 0.77, 0.48, 0.08));
            gc.fillOval(x, y, 150 + (i % 4) * 30, 35 + (i % 3) * 10);
        }

        gc.setFill(Color.web("#211E1D"));
        gc.fillRoundRect(
                outer.getX() - 8, outer.getY() - 8,
                outer.getWidth() + 16, outer.getHeight() + 16,
                outerArc + 16, outerArc + 16);

        gc.setFill(new LinearGradient(
                0, outer.getY(), 0, outer.getY() + outer.getHeight(),
                false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#505052")),
                new Stop(0.52, Color.web("#383B3F")),
                new Stop(1, Color.web("#292D32"))));
        gc.fillRoundRect(
                outer.getX(), outer.getY(),
                outer.getWidth(), outer.getHeight(), outerArc, outerArc);

        gc.setFill(new LinearGradient(
                0, inner.getY(), 0, inner.getY() + inner.getHeight(),
                false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#D8A76B")),
                new Stop(1, Color.web("#A86E45"))));
        gc.fillRoundRect(
                inner.getX(), inner.getY(),
                inner.getWidth(), inner.getHeight(), innerArc, innerArc);

        drawCenterSign(gc);
        drawKerbs(
                gc, outer.getX() + 7, outer.getY() + 7,
                outer.getWidth() - 14, outer.getHeight() - 14,
                outerArc - 14);
        drawKerbs(
                gc, inner.getX(), inner.getY(),
                inner.getWidth(), inner.getHeight(), innerArc);
        drawFinishLine(gc);
    }

    private void drawCenterSign(GraphicsContext gc) {
        gc.setFill(Color.color(0.08, 0.09, 0.09, 0.76));
        gc.fillRoundRect(354, 194, 292, 108, 12, 12);

        gc.setFill(Color.web("#687078"));
        gc.fillRect(365, 204, 270, 8);

        gc.setFill(Color.web("#263039"));
        gc.fillRoundRect(373, 220, 254, 68, 7, 7);
        gc.setStroke(Color.web("#D88751"));
        gc.setLineWidth(2);
        gc.strokeRoundRect(373, 220, 254, 68, 7, 7);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#FFF2DC"));
        gc.setFont(Font.font("Arial", FontWeight.BLACK, 22));
        gc.fillText("RACE IN PROGRESS", 500, 251);

        gc.setFill(Color.web("#E6A66B"));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        gc.fillText("ANU  ·  DESERT CIRCUIT", 500, 272);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private void drawKerbs(
            GraphicsContext gc,
            double x, double y, double width, double height, double arc) {
        gc.setLineWidth(12);
        gc.setLineDashes(22, 22);
        gc.setStroke(Color.web("#D84B43"));
        gc.strokeRoundRect(x, y, width, height, arc, arc);

        gc.setLineDashes(11, 33);
        gc.setStroke(Color.web("#F1E9D9"));
        gc.strokeRoundRect(x, y, width, height, arc, arc);
        gc.setLineDashes();
    }

    private void drawFinishLine(GraphicsContext gc) {
        CheckPoint finish = track.getFinishLine();
        if (finish == null) return;

        for (int row = 0; row < finish.getHeight() / 12; row++) {
            for (int column = 0; column < 2; column++) {
                gc.setFill((row + column) % 2 == 0
                        ? Color.WHITE : Color.web("#191B1D"));
                gc.fillRect(
                        finish.getX() + column * 7,
                        finish.getY() + row * 12,
                        7, 12);
            }
        }
    }

    private void drawTrackObject(GraphicsContext gc, TrackObject object) {
        double x = object.getX();
        double y = object.getY();
        double w = object.getWidth();
        double h = object.getHeight();

        if ("OilSpill".equals(object.getType())) {
            gc.setFill(Color.color(0.02, 0.03, 0.04, 0.38));
            gc.fillOval(x + w * 0.08, y + h * 0.67, w * 0.84, h * 0.22);
            gc.setFill(new LinearGradient(
                    x, y, x + w, y + h, false,
                    CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#171B1E")),
                    new Stop(0.55, Color.web("#34393B")),
                    new Stop(1, Color.web("#0D1012"))));
            gc.fillOval(x + w * 0.05, y + h * 0.15, w * 0.90, h * 0.68);
            gc.setFill(Color.color(0.82, 0.86, 0.84, 0.20));
            gc.fillOval(x + w * 0.19, y + h * 0.28, w * 0.38, h * 0.10);
            return;
        }

        if ("Boost".equals(object.getType())) {
            Boost boost = (Boost) object;
            gc.save();
            gc.translate(x + w / 2, y + h / 2);
            gc.rotate(boost.getDirectionDegrees());

            gc.setFill(Color.color(0.03, 0.03, 0.03, 0.45));
            gc.fillRoundRect(-w / 2, -h / 2 + 3, w, h, 8, 8);
            gc.setFill(new LinearGradient(
                    -w / 2, -h / 2, w / 2, h / 2, false,
                    CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#F0BD63")),
                    new Stop(1, Color.web("#B85B38"))));
            gc.fillRoundRect(-w / 2, -h / 2, w, h, 8, 8);

            gc.setFill(Color.web("#FFF0D1"));
            for (int i = -1; i <= 1; i++) {
                double ax = i * w * 0.23;
                gc.fillPolygon(
                        new double[]{ax - 4, ax + 6, ax - 4},
                        new double[]{-5, 0, 5}, 3);
            }

            gc.restore();
            return;
        }

        drawTrafficCone(gc, x, y, w, h);
    }

    private void drawTrafficCone(
            GraphicsContext gc, double x, double y, double w, double h) {
        double centerX = x + w / 2;

        // Ground shadow and wide base
        gc.setFill(Color.color(0.03, 0.03, 0.03, 0.42));
        gc.fillOval(x + w * 0.12, y + h * 0.70, w * 0.80, h * 0.22);

        gc.setFill(Color.web("#25292B"));
        gc.fillRoundRect(x + w * 0.16, y + h * 0.63,
                w * 0.68, h * 0.22, 4, 4);

        // Cone body
        gc.setFill(Color.web("#F17832"));
        gc.fillPolygon(
                new double[]{
                    centerX, x + w * 0.28, x + w * 0.72
                },
                new double[]{
                    y + h * 0.12, y + h * 0.66, y + h * 0.66
                },
                3);

        // Reflective white stripe
        gc.setFill(Color.web("#F5EBDD"));
        gc.fillPolygon(
                new double[]{
                    centerX - w * 0.18, centerX + w * 0.18,
                    centerX + w * 0.22, centerX - w * 0.22
                },
                new double[]{
                    y + h * 0.42, y + h * 0.42,
                    y + h * 0.51, y + h * 0.51
                },
                4);

        gc.setFill(Color.web("#FFB45D"));
        gc.fillOval(centerX - 2, y + h * 0.15, 4, 4);
    }

    private void drawVehicle(
            GraphicsContext gc, Vehicle vehicle, String color, String number) {
        gc.save();
        gc.translate(vehicle.getX(), vehicle.getY());
        gc.rotate(vehicle.getHeading());

        if (vehicle.getControlLostTimer() > 0) {
            double skew = Math.max(
                    -9, Math.min(9, vehicle.getOilDriftAngle() * 0.25));
            gc.setStroke(Color.color(0.04, 0.04, 0.04, 0.65));
            gc.setLineWidth(3);
            gc.strokeLine(-8, 14, -8 + skew, 34);
            gc.strokeLine(8, 14, 8 + skew, 34);
        }

        if (vehicle instanceof SportsCar) {
            drawFormulaCar(gc, color, number);
        } else if (vehicle instanceof Truck) {
            drawTruck(gc, color, number);
        } else {
            drawRacingBike(gc, color, number);
        }

        if (vehicle.getBoostTimer() > 0) {
            double pulse = 0.32 + 0.30 * Math.sin(gameTime * 28);
            gc.setFill(Color.color(1.0, 0.52, 0.16, pulse));
            gc.fillOval(-19, -22, 9, 15);
            gc.fillOval(10, -22, 9, 15);
            gc.fillOval(-19, 8, 9, 15);
            gc.fillOval(10, 8, 9, 15);
        }

        gc.restore();
    }

    private void drawFormulaCar(
            GraphicsContext gc, String bodyColor, String number) {
        Color paint = Color.web(bodyColor);

        gc.setFill(Color.web("#090B0D"));
        gc.fillRoundRect(-20, -28, 9, 17, 4, 4);
        gc.fillRoundRect(11, -28, 9, 17, 4, 4);
        gc.fillRoundRect(-20, 11, 9, 17, 4, 4);
        gc.fillRoundRect(11, 11, 9, 17, 4, 4);

        gc.setFill(paint.darker());
        gc.fillRoundRect(-23, -29, 46, 6, 2, 2);
        gc.fillRoundRect(-24, 23, 48, 6, 2, 2);

        gc.setFill(new LinearGradient(
                -10, -25, 10, 23, false,
                CycleMethod.NO_CYCLE,
                new Stop(0, paint.brighter()),
                new Stop(0.6, paint),
                new Stop(1, paint.darker())));
        gc.fillPolygon(
                new double[]{-7, 7, 10, 7, 4, -4, -7, -10},
                new double[]{-25, -25, -7, 10, 24, 24, 10, -7},
                8);

        gc.setFill(Color.web("#152C38"));
        gc.fillRoundRect(-6, -14, 12, 16, 5, 5);
        gc.setFill(Color.color(0.76, 0.89, 0.94, 0.86));
        gc.fillRoundRect(-5, -13, 10, 7, 4, 4);

        gc.setFill(Color.web("#FFF0BD"));
        gc.fillRoundRect(-7, -24, 4, 2, 1, 1);
        gc.fillRoundRect(3, -24, 4, 2, 1, 1);
        gc.setFill(Color.web("#FF514B"));
        gc.fillRoundRect(-7, 21, 4, 2, 1, 1);
        gc.fillRoundRect(3, 21, 4, 2, 1, 1);

        drawVehicleNumber(gc, number, paint);
    }

    private void drawTruck(
            GraphicsContext gc, String bodyColor, String number) {
        Color paint = Color.web(bodyColor);

        gc.setFill(Color.web("#101416"));
        gc.fillRoundRect(-17, -19, 7, 15, 3, 3);
        gc.fillRoundRect(10, -19, 7, 15, 3, 3);
        gc.fillRoundRect(-17, 8, 7, 15, 3, 3);
        gc.fillRoundRect(10, 8, 7, 15, 3, 3);

        gc.setFill(new LinearGradient(
                -14, -5, 14, 25, false,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#F0EEE4")),
                new Stop(1, Color.web("#879393"))));
        gc.fillRoundRect(-13, -4, 26, 30, 4, 4);

        gc.setStroke(Color.web("#687573"));
        gc.setLineWidth(1);
        gc.strokeLine(-10, 3, 10, 3);
        gc.strokeLine(-10, 9, 10, 9);
        gc.strokeLine(-10, 15, 10, 15);

        gc.setFill(paint);
        gc.fillRoundRect(-15, -27, 30, 23, 5, 5);
        gc.setFill(Color.web("#182B35"));
        gc.fillRoundRect(-10, -23, 20, 7, 3, 3);
        gc.setFill(Color.web("#FFF1BE"));
        gc.fillRoundRect(-12, -27, 5, 3, 2, 2);
        gc.fillRoundRect(7, -27, 5, 3, 2, 2);

        drawVehicleNumber(gc, number, paint);
    }

    private void drawRacingBike(
            GraphicsContext gc, String bodyColor, String number) {
        Color paint = Color.web(bodyColor);

        gc.setStroke(Color.web("#090B0D"));
        gc.setLineWidth(5);
        gc.strokeOval(-5, -28, 10, 15);
        gc.strokeOval(-5, 13, 10, 15);

        gc.setStroke(Color.web("#939A99"));
        gc.setLineWidth(2);
        gc.strokeLine(0, -17, 0, 17);
        gc.strokeLine(-8, -17, 8, -17);

        gc.setFill(paint.darker());
        gc.fillPolygon(
                new double[]{0, -9, -7, 0, 7, 9},
                new double[]{-25, -14, 5, 16, 5, -14},
                6);
        gc.setFill(new LinearGradient(
                -8, -22, 8, 9, false,
                CycleMethod.NO_CYCLE,
                new Stop(0, paint.brighter()),
                new Stop(1, paint)));
        gc.fillPolygon(
                new double[]{0, -6, -5, 0, 5, 6},
                new double[]{-22, -12, 4, 12, 4, -12},
                6);

        gc.setFill(Color.web("#26343A"));
        gc.fillRoundRect(-5, -9, 10, 13, 5, 5);
        gc.setFill(Color.web("#F0E1C6"));
        gc.fillOval(-4, -19, 8, 8);
        gc.setFill(Color.web("#242A2D"));
        gc.fillOval(-5, -21, 10, 7);

        drawVehicleNumber(gc, number, paint);
    }

    private void drawVehicleNumber(
            GraphicsContext gc, String number, Color color) {
        gc.setFill(Color.color(1, 0.97, 0.90, 0.92));
        gc.fillOval(-4, -2, 8, 8);
        gc.setFill(color.darker());
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 6));
        gc.fillText(number, -1.8, 4);
    }

    private void drawCheckpoints(GraphicsContext gc) {
        gc.save();
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 11));

        for (CheckPoint checkpoint : track.getCheckpoints()) {
            gc.setFill(Color.color(0.18, 0.95, 0.80, 0.22));
            gc.fillRect(
                    checkpoint.getX(), checkpoint.getY(),
                    checkpoint.getWidth(), checkpoint.getHeight());
            gc.setStroke(Color.web("#35E1C8"));
            gc.setLineWidth(3);
            gc.strokeRect(
                    checkpoint.getX(), checkpoint.getY(),
                    checkpoint.getWidth(), checkpoint.getHeight());
            gc.setFill(Color.WHITE);
            gc.fillText(
                    "CP " + (checkpoint.getIndex() + 1),
                    checkpoint.getX() + 4, checkpoint.getY() - 5);
        }

        CheckPoint finish = track.getFinishLine();
        if (finish != null) {
            gc.setFill(Color.color(1, 0.47, 0.28, 0.25));
            gc.fillRect(
                    finish.getX(), finish.getY(),
                    finish.getWidth(), finish.getHeight());
            gc.setStroke(Color.web("#FF754A"));
            gc.setLineWidth(3);
            gc.strokeRect(
                    finish.getX(), finish.getY(),
                    finish.getWidth(), finish.getHeight());
            gc.setFill(Color.WHITE);
            gc.fillText("FINISH", finish.getX() + 4, finish.getY() - 5);
        }

        gc.restore();
    }

    private void drawCountdown(GraphicsContext gc) {
        gc.save();
        gc.setFill(Color.color(0.03, 0.04, 0.05, 0.68));
        gc.fillRect(0, 0, WIDTH, HEIGHT);
        gc.setFill(Color.color(0.08, 0.10, 0.12, 0.96));
        gc.fillRoundRect(382, 93, 236, 314, 20, 20);
        gc.setStroke(Color.color(0.94, 0.60, 0.34, 0.82));
        gc.setLineWidth(2);
        gc.strokeRoundRect(382, 93, 236, 314, 20, 20);

        gc.setFill(Color.web("#F0BD83"));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("ANU  ·  DESERT CIRCUIT", 500, 130);

        gc.setStroke(Color.color(0.86, 0.74, 0.60, 0.30));
        gc.setLineWidth(3);
        gc.strokeOval(418, 151, 164, 164);
        gc.setStroke(Color.web("#FFB46F"));
        gc.setLineWidth(4);
        gc.strokeArc(
                418, 151, 164, 164, 90,
                raceStarted ? 300 : 360 - (countdown / 3.0) * 360,
                javafx.scene.shape.ArcType.OPEN);

        gc.setFill(Color.web("#FFF8EA"));
        gc.setFont(Font.font("Arial", FontWeight.BLACK, 105));
        gc.fillText(
                raceStarted
                        ? "GO!"
                        : Integer.toString(Math.max(1, (int) Math.ceil(countdown))),
                500, 263);

        gc.setFill(Color.web("#D8C5AC"));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        gc.fillText(raceStarted ? "RACE ON" : "GET READY", 500, 291);
        gc.restore();
    }

    public void handleKeyPressed(KeyCode code) {
        if (code == KeyCode.F2) {
            showCheckpoints = !showCheckpoints;
            render();
            return;
        }
        pressedKeys.add(code);
    }

    public void handleKeyReleased(KeyCode code) {
        pressedKeys.remove(code);
    }

    private void finishRace() {
        if (!running) return;
        running = false;
        loop.stop();

        Player winner = raceManager.getWinner();
        onFinish.accept(winner == null ? "No winner" : winner.getPlayerName());
    }

    public void stop() {
        running = false;
        pressedKeys.clear();
        if (loop != null) {
            loop.stop();
        }
    }
}