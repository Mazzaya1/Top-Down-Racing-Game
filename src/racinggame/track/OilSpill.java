/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.track;

import racinggame.vehicle.Vehicle;

public class OilSpill extends TrackObject {

    private static final double DEFAULT_DURATION = 1.0;
    private final double duration;

    public OilSpill(double x, double y, double width, double height) {
        this(x, y, width, height, DEFAULT_DURATION);
    }

    public OilSpill(
            double x, double y, double width, double height, double duration) {
        super(x, y, width, height);
        this.duration = duration;
    }

    @Override
    public boolean intersects(Vehicle vehicle) {
        if (!isActive()) {
            return false;
        }

        double centerX = getX() + getWidth() / 2;
        double centerY = getY() + getHeight() / 2;
        double radiusX = getWidth() * 0.46;
        double radiusY = getHeight() * 0.39;

        double radians = Math.toRadians(vehicle.getHeading());
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);

        double[][] tirePoints = {
            {-vehicle.getWidth() * 0.42, -vehicle.getHeight() * 0.32},
            { vehicle.getWidth() * 0.42, -vehicle.getHeight() * 0.32},
            {-vehicle.getWidth() * 0.42,  vehicle.getHeight() * 0.32},
            { vehicle.getWidth() * 0.42,  vehicle.getHeight() * 0.32},
            {0, 0}
        };

        for (double[] point : tirePoints) {
            double worldX = vehicle.getX() + point[0] * cos - point[1] * sin;
            double worldY = vehicle.getY() + point[0] * sin + point[1] * cos;
            double dx = (worldX - centerX) / radiusX;
            double dy = (worldY - centerY) / radiusY;

            if (dx * dx + dy * dy <= 1.0) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void applyEffect(Vehicle vehicle) {
        vehicle.hitOilSpill(duration);
    }

    @Override
    public String getType() {
        return "OilSpill";
    }

    public double getDuration() {
        return duration;
    }
}

