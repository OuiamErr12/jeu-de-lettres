package com.baccalaureate.model;

import java.time.LocalDateTime;

public class ValidatedWord {
    private int id;
    private String word;
    private String category;
    private String language;
    private LocalDateTime createdAt;

    public ValidatedWord() {
    }

    public ValidatedWord(String word, String category, String language) {
        this.word = word;
        this.category = category;
        this.language = language;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "ValidatedWord{" +
                "id=" + id +
                ", word='" + word + '\'' +
                ", category='" + category + '\'' +
                ", language='" + language + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
