/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.track;

/**
 *
 * @author Youssef
 */

import racinggame.vehicle.Vehicle;

public abstract class TrackObject {

    private final double x;
    private final double y;
    private final double width;
    private final double height;
    private boolean active;

    public TrackObject(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.active = true;
    }

    /** Applies this object's effect to the vehicle (polymorphic). */
    public abstract void applyEffect(Vehicle v);

    /** Name used by the UI to decide how to draw the object, e.g. "Obstacle". */
    public abstract String getType();

    public boolean intersects(Vehicle v) {

        if (!active) {
            return false;
        }

        double vLeft = v.getX() - v.getWidth() / 2;
        double vTop = v.getY() - v.getHeight() / 2;

        return vLeft < x + width
                && vLeft + v.getWidth() > x
                && vTop < y + height
                && vTop + v.getHeight() > y;
    }

    public void reset() {
        active = true;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public boolean isActive() {
        return active;
    }

    protected void setActive(boolean active) {
        this.active = active;
    }
}
