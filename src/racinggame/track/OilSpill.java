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

/**
 * Oil spill (bonus). The vehicle loses steering control for a short time and
 * keeps sliding in its current direction. The spill stays on the track.
 * While the vehicle is on the oil the timer keeps refreshing, so control comes
 * back about 1 second after it leaves the spill.
 */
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

    @Override
    public void applyEffect(Vehicle v) {
        v.loseControl(duration);
    }

    @Override
    public String getType() {
        return "OilSpill";
    }

    public double getDuration() {
        return duration;
    }
}

