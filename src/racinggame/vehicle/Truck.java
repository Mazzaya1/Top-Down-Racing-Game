/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
    package racinggame.vehicle;


public class Truck extends Vehicle {

    public Truck() {
        super("Truck", 140, 50, 70, 36, 36);
    }

    @Override
    public void onCollision() {
        loseSpeed(0.08);
    }

    @Override
    public String getSpecialEffect() {
        return "Obstacles slow it down much less";
    }
}

