/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.track;

import racinggame.vehicle.Vehicle;

public abstract class TrackObject {

    private final double x;
    private final double y;
    private final double width;
    private final double height;
    private boolean active = true;

    public TrackObject(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public abstract void applyEffect(Vehicle vehicle);

    public abstract String getType();

    public boolean intersects(Vehicle vehicle) {
        if (!active) {
            return false;
        }

        double radians = Math.toRadians(vehicle.getHeading());
        double ux = Math.cos(radians);
        double uy = Math.sin(radians);
        double vx = -uy;
        double vy = ux;

        double objectCenterX = x + width / 2;
        double objectCenterY = y + height / 2;
        double dx = objectCenterX - vehicle.getX();
        double dy = objectCenterY - vehicle.getY();

        double vehicleHalfWidth = vehicle.getWidth() / 2;
        double vehicleHalfHeight = vehicle.getHeight() / 2;
        double objectHalfWidth = width / 2;
        double objectHalfHeight = height / 2;

        if (Math.abs(dx) > objectHalfWidth
                + vehicleHalfWidth * Math.abs(ux)
                + vehicleHalfHeight * Math.abs(vx)) {
            return false;
        }

        if (Math.abs(dy) > objectHalfHeight
                + vehicleHalfWidth * Math.abs(uy)
                + vehicleHalfHeight * Math.abs(vy)) {
            return false;
        }

        if (Math.abs(dx * ux + dy * uy) > vehicleHalfWidth
                + objectHalfWidth * Math.abs(ux)
                + objectHalfHeight * Math.abs(uy)) {
            return false;
        }

        return Math.abs(dx * vx + dy * vy) <= vehicleHalfHeight
                + objectHalfWidth * Math.abs(vx)
                + objectHalfHeight * Math.abs(vy);
    }

    public void reset() {
        active = true;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public boolean isActive() { return active; }

    protected void setActive(boolean active) {
        this.active = active;
    }
}