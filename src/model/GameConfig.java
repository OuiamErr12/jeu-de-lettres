package model;

public class GameConfig {
    private static GameConfig instance;

    // Solo settings
    private int roundDuration = 60; // seconds
    private int totalGameDuration = 600; // default 10 min
    private int penaltyPerMistake = 0; // seconds deducted for wrong words
    private boolean accelerationEnabled = false;
    private int roundsForAcceleration = 3;
    private boolean lastSecondBonusEnabled = false;

    // Multiplayer settings
    private int connectionDelay = 3;
    private int votingTime = 30;
    private int inactivityTimeout = 120;

    private GameConfig() {
    }

    public static GameConfig getInstance() {
        if (instance == null) {
            instance = new GameConfig();
        }
        return instance;
    }

    // Getters and Setters
    public int getRoundDuration() {
        return roundDuration;
    }

    public void setRoundDuration(int roundDuration) {
        this.roundDuration = roundDuration;
    }

    public int getTotalGameDuration() {
        return totalGameDuration;
    }

    public void setTotalGameDuration(int totalGameDuration) {
        this.totalGameDuration = totalGameDuration;
    }

    public int getPenaltyPerMistake() {
        return penaltyPerMistake;
    }

    public void setPenaltyPerMistake(int penaltyPerMistake) {
        this.penaltyPerMistake = penaltyPerMistake;
    }

    public boolean isAccelerationEnabled() {
        return accelerationEnabled;
    }

    public void setAccelerationEnabled(boolean accelerationEnabled) {
        this.accelerationEnabled = accelerationEnabled;
    }

    public int getRoundsForAcceleration() {
        return roundsForAcceleration;
    }

    public void setRoundsForAcceleration(int roundsForAcceleration) {
        this.roundsForAcceleration = roundsForAcceleration;
    }

    public boolean isLastSecondBonusEnabled() {
        return lastSecondBonusEnabled;
    }

    public void setLastSecondBonusEnabled(boolean lastSecondBonusEnabled) {
        this.lastSecondBonusEnabled = lastSecondBonusEnabled;
    }

    public int getConnectionDelay() {
        return connectionDelay;
    }

    public void setConnectionDelay(int connectionDelay) {
        this.connectionDelay = connectionDelay;
    }

    public int getVotingTime() {
        return votingTime;
    }

    public void setVotingTime(int votingTime) {
        this.votingTime = votingTime;
    }

    public int getInactivityTimeout() {
        return inactivityTimeout;
    }

    public void setInactivityTimeout(int inactivityTimeout) {
        this.inactivityTimeout = inactivityTimeout;
    }
}
