package racinggame.vehicle;

public abstract class Vehicle {

    private static final double BOOST_MULTIPLIER = 1.5;
    private static final double REVERSE_FRACTION = 0.30;
    private static final double COAST_FRICTION = 34;
    private static final double OFF_ROAD_DRAG = 1.8;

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

    public Vehicle(
            String name,
            double maxSpeed,
            double acceleration,
            double handling,
            double width,
            double height) {
        this.name = name;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
        this.width = width;
        this.height = height;
    }

    public abstract void onCollision();

    public abstract String getSpecialEffect();

    protected void loseSpeed(double fraction) {
        speed *= 1.0 - Math.max(0, Math.min(1, fraction));
    }

    public void loseControl(double duration) {
        if (duration > 0) {
            controlLostTimer = Math.max(controlLostTimer, duration);
        }
    }

    public void hitOilSpill(double duration) {
        speed *= 0.94;
        loseControl(duration);
    }

    private void normalizeHeading() {
        heading = ((heading % 360) + 360) % 360;
    }

    private double getEffectiveMaxSpeed() {
        return maxSpeed * (boostTimer > 0 ? BOOST_MULTIPLIER : 1.0);
    }

    public void accelerate(double deltaTime) {
        if (speed < 0) {
            speed = Math.min(0, speed + acceleration * 1.25 * deltaTime);
            return;
        }

        speed = Math.min(
                getEffectiveMaxSpeed(),
                speed + acceleration * deltaTime);
    }

    public void brake(double deltaTime) {
        if (speed > 0) {
            speed = Math.max(0, speed - acceleration * 2.0 * deltaTime);
            return;
        }

        double reverseLimit = -maxSpeed * REVERSE_FRACTION;
        speed = Math.max(
                reverseLimit,
                speed - acceleration * 0.45 * deltaTime);
    }

    public void coast(double deltaTime) {
        double drop = COAST_FRICTION * deltaTime;

        if (speed > drop) {
            speed -= drop;
        } else if (speed < -drop) {
            speed += drop;
        } else {
            speed = 0;
        }
    }

    private double steeringFactor() {
        double factor = 0.30 + 0.70 * Math.min(1, Math.abs(speed) / 90.0);

        if (boostTimer > 0) {
            factor *= 0.90;
        }
        if (controlLostTimer > 0) {
            factor *= 0.30;
        }

        return factor;
    }

    public void turnLeft(double deltaTime) {
        double direction = speed < -1 ? -1 : 1;
        heading -= handling * deltaTime * steeringFactor() * direction;
        normalizeHeading();
    }

    public void turnRight(double deltaTime) {
        double direction = speed < -1 ? -1 : 1;
        heading += handling * deltaTime * steeringFactor() * direction;
        normalizeHeading();
    }

    public void applyBoost(double duration) {
        boostTimer = Math.max(boostTimer, duration);
    }

    public void updateTimers(double deltaTime) {
        boostTimer = Math.max(0, boostTimer - deltaTime);
        controlLostTimer = Math.max(0, controlLostTimer - deltaTime);

        double recovery = controlLostTimer > 0 ? 0.8 : 3.2;
        oilDriftAngle *= Math.exp(-recovery * deltaTime);

        if (Math.abs(oilDriftAngle) < 0.1) {
            oilDriftAngle = 0;
        }
    }

    public void applyOffRoadDrag(double deltaTime) {
        speed *= Math.exp(-OFF_ROAD_DRAG * deltaTime);
    }

    public void capOffRoadSpeed() {
        speed *= 0.35;
    }

    public void addOilDrift(double degrees) {
        oilDriftAngle = Math.max(
                -32, Math.min(32, oilDriftAngle + degrees));
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void setHeading(double heading) {
        this.heading = heading;
        normalizeHeading();
    }

    public void setSpeedMultiplier(double duration) {
        applyBoost(duration);
    }

    public String getName() { return name; }
    public double getMaxSpeed() { return maxSpeed; }
    public double getAcceleration() { return acceleration; }
    public double getHandling() { return handling; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public double getSpeed() { return speed; }
    public double getHeading() { return heading; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getBoostTimer() { return boostTimer; }
    public double getControlLostTimer() { return controlLostTimer; }
    public double getOilDriftAngle() { return oilDriftAngle; }
}