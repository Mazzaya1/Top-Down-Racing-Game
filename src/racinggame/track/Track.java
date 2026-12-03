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

/**
 * Holds the whole track layout (road area, checkpoints, finish line, objects,
 * start positions) so nothing about the layout is hard-coded in the vehicles.
 * Pure game logic: no JavaFX in here.
 *
 * Heading convention (same as Vehicle): 0 = up, 90 = right, 180 = down, 270 = left.
 */
public class Track {

    /** Simple rectangle used for the road area and the grass infield. */
    public static class Zone {

        private final double x, y, width, height;

        public Zone(double x, double y, double width, double height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        public boolean contains(double px, double py) {
            return px >= x && px <= x + width && py >= y && py <= y + height;
        }

        public double getX() { return x; }
        public double getY() { return y; }
        public double getWidth() { return width; }
        public double getHeight() { return height; }
    }

    /** Where a player's vehicle starts. */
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
    private final Zone outer;     // everything inside is road, except the infield
    private final Zone infield;   // grass island in the middle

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

    // ---------- building the layout ----------

    /** Add checkpoints in the order they must be crossed (4 to 6 of them). */
    public void addCheckpoint(double x, double y, double w, double h) {
        checkpoints.add(new CheckPoint(checkpoints.size(), x, y, w, h, false));
    }

    /** Call AFTER all normal checkpoints were added. */
    public void setFinishLine(double x, double y, double w, double h) {
        finishLine = new CheckPoint(checkpoints.size(), x, y, w, h, true);
    }

    public void addObject(TrackObject object) {
        objects.add(object);
    }

    public void addStartPosition(double x, double y, double heading) {
        startPositions.add(new StartPosition(x, y, heading));
    }

    // ---------- checkpoint logic ----------

    /**
     * Total crossings needed for one lap = normal checkpoints + the finish line.
     * Use this as RaceManager's totalCheckpoints.
     */
    public int getTotalCheckpoints() {
        return checkpoints.size() + (finishLine != null ? 1 : 0);
    }

    /** Checkpoint with this index; the finish line has the last index. Null if out of range. */
    public CheckPoint getCheckpoint(int index) {
        if (index >= 0 && index < checkpoints.size()) {
            return checkpoints.get(index);
        }
        if (index == checkpoints.size()) {
            return finishLine;
        }
        return null;
    }

    /**
     * True if the vehicle is touching the checkpoint the player must cross NEXT.
     * Pass player.getCheckpointsPassed() as expectedIndex. Crossing a checkpoint
     * out of order (or the finish line early) returns false, so driving back and
     * forth over the finish line never adds laps.
     */
    public boolean hasReachedCheckpoint(Vehicle v, int expectedIndex) {
        CheckPoint cp = getCheckpoint(expectedIndex);
        return cp != null && cp.contains(v);
    }

    // ---------- road / walls ----------

    /** True if the point is on the asphalt (inside the outer area, outside the grass infield). */
    public boolean isOnRoad(double px, double py) {
        return outer.contains(px, py) && !infield.contains(px, py);
    }

    public boolean isOnRoad(Vehicle v) {
        return isOnRoad(v.getX(), v.getY());
    }

    /** True if the point is inside the screen area (use to stop vehicles leaving it). */
    public boolean isInsideArea(double px, double py) {
        return px >= 0 && px <= width && py >= 0 && py <= height;
    }

    // ---------- race restart ----------

    /** Brings back obstacles that disappeared. Call when restarting the race. */
    public void resetObjects() {
        for (TrackObject o : objects) {
            o.reset();
        }
    }

    // ---------- getters ----------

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

    // ---------- default layout ----------

    /**
     * Rectangular ring circuit, driven clockwise, sized for a 1000 x 500 pane.
     * Start/finish line is on the bottom straight; cars start to its right
     * facing left (heading 270).
     */
    public static Track createDefaultTrack() {

        Track t = new Track(1000, 500,
                new Zone(50, 30, 900, 440),     // outer road edge
                new Zone(190, 150, 620, 200));  // grass infield

        // 5 checkpoints in driving order (clockwise from the start)
        t.addCheckpoint(50, 300, 140, 15);    // 0: left side, going up
        t.addCheckpoint(300, 30, 15, 120);    // 1: top, going right
        t.addCheckpoint(700, 30, 15, 120);    // 2: top right
        t.addCheckpoint(810, 250, 140, 15);   // 3: right side, going down
        t.addCheckpoint(720, 350, 15, 120);   // 4: bottom right, going left
        t.setFinishLine(490, 350, 10, 120);   // finish line (last in sequence)

        // start positions: behind the line, side by side
        t.addStartPosition(580, 385, 270);
        t.addStartPosition(580, 435, 270);

        // obstacles (disappear when hit)
        t.addObject(new Obstacle(420, 70, 30, 30));
        t.addObject(new Obstacle(880, 180, 30, 30));
        t.addObject(new Obstacle(350, 420, 30, 30));
        t.addObject(new Obstacle(100, 200, 30, 30));

        // boost pads
        t.addObject(new Boost(560, 70, 60, 30));
        t.addObject(new Boost(880, 330, 40, 40));
        t.addObject(new Boost(200, 380, 60, 30));

        // oil spills
        t.addObject(new OilSpill(120, 120, 50, 50));
        t.addObject(new OilSpill(860, 70, 50, 50));
        t.addObject(new OilSpill(620, 400, 50, 50));

        return t;
    }
}
