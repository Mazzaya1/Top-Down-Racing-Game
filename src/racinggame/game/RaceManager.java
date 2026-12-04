/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package racinggame.game;

/**
 *
 * @author Youssef
 */
public class RaceManager {

    private Player player1;
    private Player player2;

    private int totalLaps;
    private int totalCheckpoints;

    private boolean raceStarted;
    private boolean raceFinished;

    private Player winner;

    public RaceManager(Player player1, Player player2, int totalLaps, int totalCheckpoints) {
        this.player1 = player1;
        this.player2 = player2;
        this.totalLaps = Math.max(1, totalLaps);
        this.totalCheckpoints = Math.max(1, totalCheckpoints);

        this.raceStarted = false;
        this.raceFinished = false;
        this.winner = null;
    }

    public void startRace() {
        if (!raceStarted) {
            raceStarted = true;
        }
    }

    public void passCheckpoint(Player player) {
        if (!raceStarted || raceFinished || (player != player1 && player != player2)) {
            return;
        }

        player.passCheckpoint(totalCheckpoints);
        if (player.getCompletedLaps() >= totalLaps) {
            player.finish();
            winner = player;
            raceFinished = true;
        }
    }

    public Player getWinner() {
        return winner;
    }

    public boolean isRaceStarted() {
        return raceStarted;
    }

    public boolean isRaceFinished() {
        return raceFinished;
    }

    public void markRaceFinished() {
        raceFinished = true;
    }

    public int getTotalLaps() {
        return totalLaps;
    }

    public Player getPlayer1() {
        return player1;
    }

    public Player getPlayer2() {
        return player2;
    }

    public void resetRace() {
        player1.reset();
        player2.reset();

        raceStarted = false;
        raceFinished = false;
        winner = null;
    }
}
