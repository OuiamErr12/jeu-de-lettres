package com.baccalaureate;

import com.baccalaureate.config.DatabaseConfig;
import com.baccalaureate.controller.GameController;
import com.baccalaureate.model.Player;
import com.baccalaureate.repository.PlayerRepository;
import com.baccalaureate.view.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class MainApp extends Application {
    private Stage primaryStage;
    private GameController gameController;
    private PlayerRepository playerRepository;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.primaryStage.setTitle("Baccalaureate Game - لعبة الحروف");

        // Initialize database and repositories
        try {
            DatabaseConfig.initializeDatabase();
            this.playerRepository = new PlayerRepository();
            this.gameController = new GameController();
        } catch (Exception e) {
            showError("Initialization Error", "Failed to initialize the application: " + e.getMessage());
            System.exit(1);
        }

        // Show login screen
        showLoginView();
    }

    private void showLoginView() {
        LoginView loginView = new LoginView(this::handleLogin);
        Scene scene = new Scene(loginView.getView(), 800, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void handleLogin(String username) {
        if (username == null || username.trim().isEmpty()) {
            showError("Invalid Username", "Please enter a valid username.");
            return;
        }

        // Check if player exists, if not create a new one
        Player player = playerRepository.findByUsername(username)
                .orElseGet(() -> {
                    Player newPlayer = new Player(username);
                    return playerRepository.save(newPlayer);
                });

        if (player != null) {
            // Show game menu or main game view
            showMainMenu(player);
        } else {
            showError("Login Failed", "Failed to create or retrieve player account.");
        }
    }

    private void showMainMenu(Player player) {
        // TODO: Implement main menu view
        // For now, just show a welcome message
        showInfo("Welcome", "Welcome, " + player.getUsername() + "!");
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void stop() {
        // Clean up resources
        if (gameController != null) {
            gameController.shutdown();
        }
        DatabaseConfig.closeConnection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
