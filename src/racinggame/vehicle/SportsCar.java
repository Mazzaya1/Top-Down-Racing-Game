/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.vehicle;

s
public class SportsCar extends Vehicle {

    public SportsCar() {
        super("Sports Car", 250, 100, 120, 30, 30);
    }

    @Override
    public void onCollision() {
        loseSpeed(0.25);
        loseControl(0.8);
    }

    @Override
    public String getSpecialEffect() {
        return "Loses more control after hitting an obstacle";
    }
}
    

