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

public class OilSpill extends TrackObject {

    private static final double DEFAULT_DURATION = 1.0; // seconds

    private final double duration;

    public OilSpill(double x, double y, double width, double height) {
        this(x, y, width, height, DEFAULT_DURATION);
    }

    public OilSpill(double x, double y, double width, double height, double duration) {
        super(x, y, width, height);
        this.duration = duration;
    }

    public void applyEffect(Vehicle v) {
        v.hitOilSpill(duration);
    }

    public String getType() {
        return "OilSpill";
    }

    public double getDuration() {
        return duration;
    }
}

