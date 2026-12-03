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
 * An invisible rectangle placed around the circuit. Checkpoints must be
 * crossed in order (index 0, 1, 2 ...). The finish line is also a CheckPoint:
 * it is always the LAST one in the sequence, so a lap only counts after all
 * normal checkpoints were crossed first.
 *
 * x / y is the TOP-LEFT corner.
 */
public class CheckPoint {

    private final int index;
    private final double x;
    private final double y;
    private final double width;
    private final double height;
    private final boolean finishLine;

    public CheckPoint(int index, double x, double y, double width, double height, boolean finishLine) {
        this.index = index;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.finishLine = finishLine;
    }

    /** True if the vehicle's bounding box overlaps this checkpoint (vehicle x/y = center). */
    public boolean contains(Vehicle v) {

        double vLeft = v.getX() - v.getWidth() / 2;
        double vTop = v.getY() - v.getHeight() / 2;

        return vLeft < x + width
                && vLeft + v.getWidth() > x
                && vTop < y + height
                && vTop + v.getHeight() > y;
    }

    public int getIndex() {
        return index;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public boolean isFinishLine() {
        return finishLine;
    }
}
