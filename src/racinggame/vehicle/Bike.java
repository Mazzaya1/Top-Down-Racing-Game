/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.vehicle;
public class Bike extends Vehicle {

    public Bike() {
        super("Bike", 200, 85, 150, 24, 24);
    }

    @Override
    public void onCollision() {
        loseSpeed(0.45);
    }

    @Override
    public String getSpecialEffect() {
        return "Hitting an obstacle costs more speed";
    }
}
    

