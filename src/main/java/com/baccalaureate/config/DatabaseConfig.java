package com.baccalaureate.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Paths;

public class DatabaseConfig {
    private static final String DB_URL = "jdbc:sqlite:"
            + Paths.get(System.getProperty("user.home"), ".baccalaureate", "game.db").toString();
    private static Connection connection;

    static {
        try {
            // Load SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
            // Create database directory if it doesn't exist
            Paths.get(System.getProperty("user.home"), ".baccalaureate").toFile().mkdirs();
            // Initialize the database
            initializeDatabase();
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
        }
    }

    public static void initializeDatabase() throws SQLException {
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement()) {

            // Create tables if they don't exist
            stmt.execute("""
                        CREATE TABLE IF NOT EXISTS validated_words (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            word TEXT NOT NULL,
                            category TEXT NOT NULL,
                            language TEXT NOT NULL,
                            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                            UNIQUE(word, category, language)
                        )
                    """);

            stmt.execute("""
                        CREATE TABLE IF NOT EXISTS players (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            username TEXT UNIQUE NOT NULL,
                            total_games INTEGER DEFAULT 0,
                            total_points INTEGER DEFAULT 0,
                            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                        )
                    """);

            stmt.execute("""
                        CREATE TABLE IF NOT EXISTS game_sessions (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            player_id INTEGER,
                            score INTEGER DEFAULT 0,
                            mode TEXT NOT NULL,
                            played_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                            FOREIGN KEY (player_id) REFERENCES players(id)
                        )
                    """);
        }
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
            // Enable foreign key constraints
            connection.createStatement().execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }
}
