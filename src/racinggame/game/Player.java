/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.game;
import racinggame.vehicle.Vehicle;

/**
 *
 * @author Youssef
 */
public class Player {

    private String playerName;
    private Vehicle vehicle;
    private int completedLaps;
    private int checkpointsPassed;
    private boolean finished;

    public Player(String playerName, Vehicle vehicle) {
        this.playerName = playerName;
        this.vehicle = vehicle;
        this.completedLaps = 0;
        this.checkpointsPassed = 0;
        this.finished = false;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public int getCompletedLaps() {
        return completedLaps;
    }

    public int getCheckpointsPassed() {
        return checkpointsPassed;
    }

    public boolean isFinished() {
        return finished;
    }

    public void passCheckpoint(int totalCheckpoints) {

        if (finished || totalCheckpoints <= 0) {
            return;
        }

        checkpointsPassed++;

        if (checkpointsPassed >= totalCheckpoints) {
            checkpointsPassed = 0;
            completedLaps++;
        }
    }

    public void finish() {
        finished = true;
    }

    public void reset() {
        completedLaps = 0;
        checkpointsPassed = 0;
        finished = false;
    }
}
