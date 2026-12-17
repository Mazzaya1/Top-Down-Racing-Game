/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.track;

/**
 *
 * @author Youssef
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import racinggame.vehicle.Vehicle;

public class Track {

    public static class Zone {

        private final double x, y, width, height;
        private final double cornerRadius;

        public Zone(double x, double y, double width, double height) {
            this(x, y, width, height, 0);
        }

        public Zone(double x, double y, double width, double height, double cornerRadius) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.cornerRadius = Math.max(0, Math.min(cornerRadius, Math.min(width, height) / 2));
        }

        public boolean contains(double px, double py) {
            if (px < x || px > x + width || py < y || py > y + height) {
                return false;
            }
            if (cornerRadius == 0) {
                return true;
            }

            double nearestX = Math.max(x + cornerRadius, Math.min(px, x + width - cornerRadius));
            double nearestY = Math.max(y + cornerRadius, Math.min(py, y + height - cornerRadius));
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

        private final double x, y, heading;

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
    private CheckPoint finishLine;
    private final List<TrackObject> objects = new ArrayList<>();
    private final List<StartPosition> startPositions = new ArrayList<>();

    public Track(double width, double height, Zone outer, Zone infield) {
        this.width = width;
        this.height = height;
        this.outer = outer;
        this.infield = infield;
    }

    public void addCheckpoint(double x, double y, double w, double h) {
        checkpoints.add(new CheckPoint(checkpoints.size(), x, y, w, h, false));
    }

    public void setFinishLine(double x, double y, double w, double h) {
        finishLine = new CheckPoint(checkpoints.size(), x, y, w, h, true);
    }

    public void addObject(TrackObject object) {
        objects.add(object);
    }

    public void addStartPosition(double x, double y, double heading) {
        startPositions.add(new StartPosition(x, y, heading));
    }

    public int getTotalCheckpoints() {
        return checkpoints.size() + (finishLine != null ? 1 : 0);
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

    public boolean hasReachedCheckpoint(Vehicle v, int expectedIndex) {
        CheckPoint cp = getCheckpoint(expectedIndex);
        return cp != null && cp.contains(v);
    }

    public boolean isOnRoad(double px, double py) {
        return outer.contains(px, py) && !infield.contains(px, py);
    }

    public boolean isOnRoad(Vehicle v) {
        return isOnRoad(v.getX(), v.getY());
    }

    public boolean isInsideArea(double px, double py) {
        return px >= 0 && px <= width && py >= 0 && py <= height;
    }

    public void resetObjects() {
        for (TrackObject o : objects) {
            o.reset();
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

        Track t = new Track(1000, 500,
                new Zone(48, 24, 904, 452, 184),   
                new Zone(184, 138, 632, 224, 136)); 

        t.addCheckpoint(48, 265, 142, 14);     
        t.addCheckpoint(330, 24, 14, 116);     
        t.addCheckpoint(656, 24, 14, 116);    
        t.addCheckpoint(810, 232, 142, 14);    
        t.addCheckpoint(656, 362, 14, 114);    
        t.addCheckpoint(656, 362, 14, 114);    
        t.setFinishLine(493, 362, 14, 114);   

        t.addStartPosition(572, 391, 270);
        t.addStartPosition(572, 431, 270);

        t.addObject(new Obstacle(420, 68, 30, 30));
        t.addObject(new Obstacle(866, 224, 30, 30));
        t.addObject(new Obstacle(350, 414, 30, 30));
        t.addObject(new Obstacle(102, 234, 30, 30));

        t.addObject(new Boost(560, 62, 64, 32, 2.0, 0));    // top straight: right
        t.addObject(new Boost(864, 318, 48, 38, 2.0, 90));  // right straight: down
        t.addObject(new Boost(202, 397, 64, 32, 2.0, 180)); // bottom straight: left

        t.addObject(new OilSpill(112, 116, 48, 42, 1.15));
        t.addObject(new OilSpill(840, 86, 48, 42, 1.15));
        t.addObject(new OilSpill(618, 402, 48, 42, 1.15));

        return t;
    }
}
