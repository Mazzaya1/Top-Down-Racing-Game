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
 * A cone / rock / barrel. The slowdown depends on the vehicle type, so this
 * class just calls the vehicle's own onCollision().
 *
 * Design choice (kept consistent): an obstacle DISAPPEARS after it is hit.
 */
public class Obstacle extends TrackObject {

    public Obstacle(double x, double y, double width, double height) {
        super(x, y, width, height);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.onCollision();
        setActive(false);
    }

    @Override
    public String getType() {
        return "Obstacle";
    }
}
