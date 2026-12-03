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
 * A speed pad. Gives the vehicle a temporary speed increase.
 * The pad stays on the track (driving over it again refreshes the timer).
 */
public class Boost extends TrackObject {

    private static final double DEFAULT_DURATION = 2.0; // seconds

    private final double duration;

    public Boost(double x, double y, double width, double height) {
        this(x, y, width, height, DEFAULT_DURATION);
    }

    public Boost(double x, double y, double width, double height, double duration) {
        super(x, y, width, height);
        this.duration = duration;
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.applyBoost(duration);
    }

    @Override
    public String getType() {
        return "Boost";
    }

    public double getDuration() {
        return duration;
    }
}
