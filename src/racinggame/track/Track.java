/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.track;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import racinggame.vehicle.Vehicle;

public class Track {

    public static class Zone {

        private final double x;
        private final double y;
        private final double width;
        private final double height;
        private final double cornerRadius;

        public Zone(double x, double y, double width, double height) {
            this(x, y, width, height, 0);
        }

        public Zone(
                double x, double y, double width, double height,
                double cornerRadius) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.cornerRadius = Math.max(
                    0, Math.min(cornerRadius, Math.min(width, height) / 2));
        }

        public boolean contains(double px, double py) {
            if (px < x || px > x + width || py < y || py > y + height) {
                return false;
            }
            if (cornerRadius == 0) {
                return true;
            }

            double nearestX = Math.max(
                    x + cornerRadius, Math.min(px, x + width - cornerRadius));
            double nearestY = Math.max(
                    y + cornerRadius, Math.min(py, y + height - cornerRadius));
            double dx = px - nearestX;
            double dy = py - nearestY;
            return dx * dx + dy * dy <= cornerRadius * cornerRadius;
        }

        public double getX() { return x; }
        public double getY() { return y; }
        public double getWidth() { return width; }
        public double getHeight() { return height; }
        public double getCornerRadius() { return cornerRadius; }
    }

    public static class StartPosition {

        private final double x;
        private final double y;
        private final double heading;

        public StartPosition(double x, double y, double heading) {
            this.x = x;
            this.y = y;
            this.heading = heading;
        }

        public double getX() { return x; }
        public double getY() { return y; }
        public double getHeading() { return heading; }
    }

    private final double width;
    private final double height;
    private final Zone outer;
    private final Zone infield;
    private final List<CheckPoint> checkpoints = new ArrayList<>();
    private final List<TrackObject> objects = new ArrayList<>();
    private final List<StartPosition> startPositions = new ArrayList<>();
    private CheckPoint finishLine;

    public Track(double width, double height, Zone outer, Zone infield) {
        this.width = width;
        this.height = height;
        this.outer = outer;
        this.infield = infield;
    }

    public void addCheckpoint(double x, double y, double w, double h) {
        checkpoints.add(new CheckPoint(
                checkpoints.size(), x, y, w, h, false));
    }

    public void setFinishLine(double x, double y, double w, double h) {
        finishLine = new CheckPoint(
                checkpoints.size(), x, y, w, h, true);
    }

    public void addObject(TrackObject object) {
        objects.add(object);
    }

    public void addStartPosition(double x, double y, double heading) {
        startPositions.add(new StartPosition(x, y, heading));
    }

    public int getTotalCheckpoints() {
        return checkpoints.size() + (finishLine == null ? 0 : 1);
    }

    public CheckPoint getCheckpoint(int index) {
        if (index >= 0 && index < checkpoints.size()) {
            return checkpoints.get(index);
        }
        if (index == checkpoints.size()) {
            return finishLine;
        }
        return null;
    }

    public boolean hasReachedCheckpoint(Vehicle vehicle, int expectedIndex) {
        CheckPoint checkpoint = getCheckpoint(expectedIndex);
        return checkpoint != null && checkpoint.contains(vehicle);
    }

    public boolean isOnRoad(double px, double py) {
        return outer.contains(px, py) && !infield.contains(px, py);
    }

    public boolean isOnRoad(Vehicle vehicle) {
        double radians = Math.toRadians(vehicle.getHeading());
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        double halfWidth = vehicle.getWidth() / 2;
        double halfHeight = vehicle.getHeight() / 2;

        double[][] points = {
            {0, 0},
            {-halfWidth, -halfHeight},
            {halfWidth, -halfHeight},
            {-halfWidth, halfHeight},
            {halfWidth, halfHeight}
        };

        for (double[] point : points) {
            double px = vehicle.getX() + point[0] * cos - point[1] * sin;
            double py = vehicle.getY() + point[0] * sin + point[1] * cos;
            if (!isOnRoad(px, py)) {
                return false;
            }
        }

        return true;
    }

    public boolean isInsideArea(double px, double py) {
        return px >= 0 && px <= width && py >= 0 && py <= height;
    }

    public void resetObjects() {
        for (TrackObject object : objects) {
            object.reset();
        }
    }

    public List<CheckPoint> getCheckpoints() {
        return Collections.unmodifiableList(checkpoints);
    }

    public CheckPoint getFinishLine() {
        return finishLine;
    }

    public List<TrackObject> getObjects() {
        return Collections.unmodifiableList(objects);
    }

    public StartPosition getStartPosition(int playerIndex) {
        return startPositions.get(playerIndex);
    }

    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public Zone getOuter() { return outer; }
    public Zone getInfield() { return infield; }

    public static Track createDefaultTrack() {
        Track track = new Track(
                1000, 500,
                new Zone(48, 24, 904, 452, 184),
                new Zone(184, 138, 632, 224, 136));

        track.addCheckpoint(48, 265, 142, 14);
        track.addCheckpoint(330, 24, 14, 116);
        track.addCheckpoint(656, 24, 14, 116);
        track.addCheckpoint(810, 232, 142, 14);
        track.addCheckpoint(656, 362, 14, 114);
        track.addCheckpoint(330, 362, 14, 114);
        track.setFinishLine(493, 362, 14, 114);

        track.addStartPosition(572, 391, 270);
        track.addStartPosition(572, 431, 270);

        track.addObject(new Obstacle(420, 68, 30, 30));
        track.addObject(new Obstacle(866, 224, 30, 30));
        track.addObject(new Obstacle(350, 414, 30, 30));
        track.addObject(new Obstacle(102, 234, 30, 30));

        track.addObject(new Boost(560, 62, 64, 32, 2.0, 0));
        track.addObject(new Boost(864, 318, 48, 38, 2.0, 90));
        track.addObject(new Boost(202, 397, 64, 32, 2.0, 180));

        track.addObject(new OilSpill(112, 116, 48, 42, 1.15));
        track.addObject(new OilSpill(840, 86, 48, 42, 1.15));
        track.addObject(new OilSpill(618, 402, 48, 42, 1.15));

        return track;
    }
}
