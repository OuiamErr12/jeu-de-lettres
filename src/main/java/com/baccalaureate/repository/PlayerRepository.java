package com.baccalaureate.repository;

import com.baccalaureate.config.DatabaseConfig;
import com.baccalaureate.model.Player;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PlayerRepository {
    private static final String INSERT_PLAYER = 
        "INSERT OR IGNORE INTO players (username, total_games, total_points) VALUES (?, ?, ?)";
    private static final String UPDATE_PLAYER = 
        "UPDATE players SET username = ?, total_games = ?, total_points = ? WHERE id = ?";
    private static final String FIND_BY_ID = 
        "SELECT * FROM players WHERE id = ?";
    private static final String FIND_BY_USERNAME = 
        "SELECT * FROM players WHERE username = ?";
    private static final String FIND_ALL = 
        "SELECT * FROM players ORDER BY total_points DESC";

    public Player save(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null");
        }

        try (Connection conn = DatabaseConfig.getConnection()) {
            if (player.getId() == 0) {
                // New player
                try (PreparedStatement stmt = conn.prepareStatement(
                        INSERT_PLAYER, Statement.RETURN_GENERATED_KEYS)) {
                    
                    stmt.setString(1, player.getUsername());
                    stmt.setInt(2, player.getTotalGames());
                    stmt.setInt(3, player.getTotalPoints());
                    
                    int affectedRows = stmt.executeUpdate();
                    if (affectedRows == 0) {
                        throw new SQLException("Creating player failed, no rows affected.");
                    }
                    
                    try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            player.setId(generatedKeys.getInt(1));
                        } else {
                            throw new SQLException("Creating player failed, no ID obtained.");
                        }
                    }
                }
            } else {
                // Update existing player
                try (PreparedStatement stmt = conn.prepareStatement(UPDATE_PLAYER)) {
                    stmt.setString(1, player.getUsername());
                    stmt.setInt(2, player.getTotalGames());
                    stmt.setInt(3, player.getTotalPoints());
                    stmt.setInt(4, player.getId());
                    
                    int affectedRows = stmt.executeUpdate();
                    if (affectedRows == 0) {
                        throw new SQLException("Updating player failed, no rows affected.");
                    }
                }
            }
            
            return player;
            
        } catch (SQLException e) {
            System.err.println("Error saving player: " + e.getMessage());
            return null;
        }
    }

    public Optional<Player> findById(int id) {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_ID)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToPlayer(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error finding player by ID: " + e.getMessage());
        }
        
        return Optional.empty();
    }

    public Optional<Player> findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return Optional.empty();
        }
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_USERNAME)) {
            
            stmt.setString(1, username.trim().toLowerCase());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToPlayer(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error finding player by username: " + e.getMessage());
        }
        
        return Optional.empty();
    }

    public List<Player> findAll() {
        List<Player> players = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(FIND_ALL)) {
            
            while (rs.next()) {
                players.add(mapResultSetToPlayer(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error retrieving all players: " + e.getMessage());
        }
        
        return players;
    }

    private Player mapResultSetToPlayer(ResultSet rs) throws SQLException {
        Player player = new Player();
        player.setId(rs.getInt("id"));
        player.setUsername(rs.getString("username"));
        player.setTotalGames(rs.getInt("total_games"));
        player.setTotalPoints(rs.getInt("total_points"));
        return player;
    }
}
