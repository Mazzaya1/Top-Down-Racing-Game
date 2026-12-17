
package racinggame.track;

import racinggame.vehicle.Vehicle;

public class Obstacle extends TrackObject {

    public Obstacle(double x, double y, double width, double height) {
        super(x, y, width, height);
    }

    public void applyEffect(Vehicle vehicle) {
        vehicle.onCollision();
    }

    public String getType() {
        return "Obstacle";
    }
}