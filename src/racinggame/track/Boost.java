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

public class Boost extends TrackObject {

    private static final double DEFAULT_DURATION = 2.0; 

    private final double duration;
    private final double directionDegrees;

    public Boost(double x, double y, double width, double height) {
        this(x, y, width, height, DEFAULT_DURATION, 0);
    }

    public Boost(double x, double y, double width, double height, double duration) {
        this(x, y, width, height, duration, 0);
    }

    public Boost(double x, double y, double width, double height,
                 double duration, double directionDegrees) {
        super(x, y, width, height);
        this.duration = duration;
        this.directionDegrees = directionDegrees;
    }

    public void applyEffect(Vehicle v) {
        v.applyBoost(duration);
    }

    public String getType() {
        return "Boost";
    }

    public double getDuration() {
        return duration;
    }

    public double getDirectionDegrees() {
        return directionDegrees;
    }
}
