package com.baccalaureate.model;

import java.time.LocalDateTime;

public class Player {
    private int id;
    private String username;
    private int totalGames;
    private int totalPoints;
    private LocalDateTime createdAt;

    public Player() {
    }

    public Player(String username) {
        this.username = username;
        this.totalGames = 0;
        this.totalPoints = 0;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getTotalGames() {
        return totalGames;
    }

    public void setTotalGames(int totalGames) {
        this.totalGames = totalGames;
    }

    public int getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(int totalPoints) {
        this.totalPoints = totalPoints;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void incrementGames() {
        this.totalGames++;
    }

    public void addPoints(int points) {
        this.totalPoints += points;
    }

    @Override
    public String toString() {
        return "Player{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", totalGames=" + totalGames +
                ", totalPoints=" + totalPoints +
                ", createdAt=" + createdAt +
                '}';
    }
}
