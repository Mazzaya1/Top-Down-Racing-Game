/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.vehicle;
public abstract class Vehicle {

    private static final double BOOST_MULTIPLIER = 1.5;
    private static final double REVERSE_FRACTION = 0.3;   // max reverse speed = 30% of maxSpeed
    private static final double FRICTION = 60;            // coasting deceleration
    private static final double OFF_ROAD_FRACTION = 0.35; // speed cap on grass

    private final String name;
    private final double maxSpeed;
    private final double acceleration;
    private final double handling;
    private final double width;
    private final double height;

    private double speed;
    private double heading;
    private double x;
    private double y;

    private double boostTimer;       
    private double controlLostTimer;  

    public Vehicle(String name, double maxSpeed, double acceleration, double handling,
                   double width, double height) {

        this.name = name;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
        this.width = width;
        this.height = height;

        this.speed = 0;
        this.heading = 0;
        this.boostTimer = 0;
        this.controlLostTimer = 0;
    }

    public abstract void onCollision();

    public abstract String getSpecialEffect();
    public void accelerate(double deltaTime) {
        speed += acceleration * deltaTime;

        double limit = getEffectiveMaxSpeed();
        if (speed > limit) {
            speed = limit;
        }
    }

    public void brake(double deltaTime) {
        speed -= acceleration * 2 * deltaTime;

        double reverseLimit = -maxSpeed * REVERSE_FRACTION;
        if (speed < reverseLimit) {
            speed = reverseLimit;
        }
    }
    public void coast(double deltaTime) {
        double drop = FRICTION * deltaTime;

        if (speed > drop) {
            speed -= drop;
        } else if (speed < -drop) {
            speed += drop;
        } else {
            speed = 0;
        }
    }

    public void turnLeft(double deltaTime) {
        if (canSteer()) {
            heading -= handling * deltaTime * getTurnFactor();
            normalizeHeading();
        }
    }

    public void turnRight(double deltaTime) {
        if (canSteer()) {
            heading += handling * deltaTime * getTurnFactor();
            normalizeHeading();
        }
    }
    
}
