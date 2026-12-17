/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.vehicle;

public abstract class Vehicle {

    private static final double BOOST_MULTIPLIER = 1.5;
    private static final double REVERSE_FRACTION = 0.3;   
    private static final double FRICTION = 60;           
    private static final double OFF_ROAD_FRACTION = 0.35;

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
    private double oilDriftAngle;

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

    protected double getTurnFactor() {
        if (boostTimer > 0) 
            return 1.5;
        else
            return 1.0;
    }

    protected void loseSpeed(double fraction) {
        speed *= (1.0 - fraction);
    }

    public void loseControl(double duration) {
        if (duration <= 0) return;
        this.controlLostTimer = Math.max(controlLostTimer, duration);
    }

    public void hitOilSpill(double duration) {
        if (controlLostTimer <= 0) {
            speed *= 0.88;
        }
        loseControl(duration);
    }

    protected boolean canSteer() {
        return controlLostTimer <= 0;
    }

    private void normalizeHeading() {
        while (heading < 0) {
            heading += 360;
        }
        while (heading >= 360) {
            heading -= 360;
        }
    }

    protected double getEffectiveMaxSpeed() {
        double baseMax = maxSpeed;

        if (boostTimer > 0) 
            baseMax *= BOOST_MULTIPLIER;
        return baseMax;
    }

    public void accelerate(double deltaTime) {
        speed += acceleration * deltaTime;
        double limit = getEffectiveMaxSpeed();
        if (speed > limit) 
            speed = limit;
    }

    public void brake(double deltaTime) {
        speed -= acceleration * 2 * deltaTime;
        double reverseLimit = -maxSpeed * REVERSE_FRACTION;
        if (speed < reverseLimit) 
            speed = reverseLimit;
    }

    public void coast(double deltaTime) {
        double drop = FRICTION * deltaTime;
        if (speed > drop) 
            speed -= drop;
        else if (speed < -drop) 
            speed += drop;
        else 
            speed = 0;
    }

    public void turnLeft(double deltaTime) {
        double factor = getTurnFactor();
        if (!canSteer()) 
            factor *= 0.32;
        heading -= handling * deltaTime * factor;
        normalizeHeading();
    }

    public void turnRight(double deltaTime) {
        double factor = getTurnFactor();
        if (!canSteer()) 
            factor *= 0.32;
        heading += handling * deltaTime * factor;
        normalizeHeading();
    }

    public void applyBoost(double duration) {
        boostTimer = duration;
    }

    public void updateTimers(double deltaTime) {
        if (boostTimer > 0) {
            boostTimer -= deltaTime;
            if (boostTimer < 0) {
                boostTimer = 0;
            }
        }

        if (controlLostTimer > 0) {
            controlLostTimer -= deltaTime;
            if (controlLostTimer < 0) {
                controlLostTimer = 0;
            }
        }

        double recovery = controlLostTimer > 0 ? 0.45 : 3.2;
        oilDriftAngle *= Math.exp(-recovery * deltaTime);
        if (Math.abs(oilDriftAngle) < 0.1) oilDriftAngle = 0;
    }

    public void capOffRoadSpeed() {
        double cappedSpeed = speed * OFF_ROAD_FRACTION;
        if (Math.abs(speed) > cappedSpeed) 
            speed = cappedSpeed;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public double getSpeed() { return speed; }
    public double getHeading() { return heading; }
    public double getMaxSpeed() { return maxSpeed; }
    public double getAcceleration() { return acceleration; }
    public double getHandling() { return handling; }
    public String getName() { return name; }
    public double getBoostTimer() { return boostTimer; }
    public double getControlLostTimer() { return controlLostTimer; }
    public double getOilDriftAngle() { return oilDriftAngle; }

    public void addOilDrift(double degrees) {
        oilDriftAngle = Math.max(-32, Math.min(32, oilDriftAngle + degrees));
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void setHeading(double heading) {
        this.heading = heading;
        normalizeHeading();
    }

    public void setSpeedMultiplier(double boostTimer) {
        this.boostTimer = boostTimer;
    }
}
