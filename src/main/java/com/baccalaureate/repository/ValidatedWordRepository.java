package com.baccalaureate.repository;

import com.baccalaureate.config.DatabaseConfig;
import com.baccalaureate.model.ValidatedWord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ValidatedWordRepository {
    private static final String INSERT_WORD = 
        "INSERT OR IGNORE INTO validated_words (word, category, language) VALUES (?, ?, ?)";
    private static final String FIND_BY_WORD_AND_CATEGORY = 
        "SELECT * FROM validated_words WHERE word = ? AND category = ?";
    private static final String FIND_ALL = 
        "SELECT * FROM validated_words";

    public void saveWord(String word, String category, String language) {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_WORD)) {
            
            stmt.setString(1, word.toLowerCase());
            stmt.setString(2, category);
            stmt.setString(3, language);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error saving word to database: " + e.getMessage());
        }
    }

    public boolean wordExists(String word, String category) {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_WORD_AND_CATEGORY)) {
            
            stmt.setString(1, word.toLowerCase());
            stmt.setString(2, category);
            
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking if word exists: " + e.getMessage());
            return false;
        }
    }

    public List<ValidatedWord> findAll() {
        List<ValidatedWord> words = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(FIND_ALL)) {
            
            while (rs.next()) {
                ValidatedWord word = new ValidatedWord();
                word.setId(rs.getInt("id"));
                word.setWord(rs.getString("word"));
                word.setCategory(rs.getString("category"));
                word.setLanguage(rs.getString("language"));
                word.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                words.add(word);
            }
            
        } catch (SQLException e) {
            System.err.println("Error retrieving all words: " + e.getMessage());
        }
        
        return words;
    }
}
