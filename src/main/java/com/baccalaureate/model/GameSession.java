package com.baccalaureate.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class GameSession {
    private int id;
    private int playerId;
    private int score;
    private GameMode mode;
    private LocalDateTime playedAt;
    private Map<String, String> answers;
    private char currentLetter;
    private boolean isCompleted;

    public GameSession() {
        this.answers = new HashMap<>();
        this.playedAt = LocalDateTime.now();
        this.isCompleted = false;
    }

    public GameSession(int playerId, GameMode mode, char currentLetter) {
        this();
        this.playerId = playerId;
        this.mode = mode;
        this.currentLetter = Character.toUpperCase(currentLetter);
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPlayerId() {
        return playerId;
    }

    public void setPlayerId(int playerId) {
        this.playerId = playerId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void addToScore(int points) {
        this.score += points;
    }

    public GameMode getMode() {
        return mode;
    }

    public void setMode(GameMode mode) {
        this.mode = mode;
    }

    public LocalDateTime getPlayedAt() {
        return playedAt;
    }

    public void setPlayedAt(LocalDateTime playedAt) {
        this.playedAt = playedAt;
    }

    public Map<String, String> getAnswers() {
        return answers;
    }

    public void setAnswers(Map<String, String> answers) {
        this.answers = answers;
    }

    public void addAnswer(String category, String answer) {
        this.answers.put(category, answer);
    }

    public char getCurrentLetter() {
        return currentLetter;
    }

    public void setCurrentLetter(char currentLetter) {
        this.currentLetter = Character.toUpperCase(currentLetter);
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    @Override
    public String toString() {
        return "GameSession{" +
                "id=" + id +
                ", playerId=" + playerId +
                ", score=" + score +
                ", mode=" + mode +
                ", playedAt=" + playedAt +
                ", currentLetter=" + currentLetter +
                ", isCompleted=" + isCompleted +
                '}';
    }
}
