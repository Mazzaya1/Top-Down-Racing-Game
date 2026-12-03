/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.vehicle;

/**
 *
 * @author Youssef
 */
public abstract class Vehicle {

    protected double speed;
    protected double maxSpeed;
    protected double acceleration;
    protected double handling;
    protected double heading;

    protected double x;
    protected double y;

    public Vehicle(double maxSpeed, double acceleration, double handling) {

        this.speed = 0;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;

        this.heading = 0;
    }

    public void accelerate(double deltaTime) {
        speed += acceleration * deltaTime;

        if (speed > maxSpeed) {
            speed = maxSpeed;
        }
    }

    public void brake(double deltaTime) {
        speed -= acceleration * 2 * deltaTime;

        if (speed < 0) {
            speed = 0;
        }
    }

    
    public void turnLeft(double deltaTime) {
        heading -= handling * deltaTime;
    }

    public void turnRight(double deltaTime) {
        heading += handling * deltaTime;
    }

    public void update(double deltaTime) {

        double radians = Math.toRadians(heading);

        x += speed * Math.sin(radians) * deltaTime;
        y -= speed * Math.cos(radians) * deltaTime;
    }

    public double getSpeed() {
        return speed;
    }

    public double getHeading() {
        return heading;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}
    
