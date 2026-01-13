package com.baccalaureate.controller;

import com.baccalaureate.model.*;
import com.baccalaureate.repository.PlayerRepository;
import com.baccalaureate.repository.ValidatedWordRepository;
import com.baccalaureate.service.WordValidationService;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableMap;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GameController {
    private final WordValidationService validationService;
    private final PlayerRepository playerRepository;
    private final ValidatedWordRepository wordRepository;
    private final ExecutorService executorService;
    
    private Player currentPlayer;
    private GameSession currentSession;
    private final ObservableMap<GameCategory, StringProperty> answers;
    private final ListProperty<GameCategory> categories;
    private final StringProperty currentLetter;
    private final BooleanProperty gameInProgress;
    private final IntegerProperty score;
    private final IntegerProperty timeRemaining;
    
    public GameController() {
        this.wordRepository = new ValidatedWordRepository();
        this.validationService = new WordValidationService(wordRepository);
        this.playerRepository = new PlayerRepository();
        this.executorService = Executors.newCachedThreadPool();
        
        this.answers = FXCollections.observableHashMap();
        this.categories = new SimpleListProperty<>(FXCollections.observableArrayList());
        this.currentLetter = new SimpleStringProperty("");
        this.gameInProgress = new SimpleBooleanProperty(false);
        this.score = new SimpleIntegerProperty(0);
        this.timeRemaining = new SimpleIntegerProperty(180); // 3 minutes
        
        initializeCategories();
    }
    
    private void initializeCategories() {
        categories.setAll(GameCategory.getDefaultCategories());
        categories.forEach(category -> 
            answers.put(category, new SimpleStringProperty(""))
        );
    }
    
    public void startNewGame(Player player, GameMode mode) {
        this.currentPlayer = player;
        this.currentSession = new GameSession(
            player.getId(), 
            mode, 
            getRandomLetter()
        );
        
        // Reset game state
        answers.values().forEach(prop -> prop.set(""));
        score.set(0);
        timeRemaining.set(180);
        currentLetter.set(String.valueOf(currentSession.getCurrentLetter()));
        gameInProgress.set(true);
        
        // Start game timer
        startGameTimer();
    }
    
    private char getRandomLetter() {
        // English alphabet letters, you can customize this based on your needs
        String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        Random random = new Random();
        return letters.charAt(random.nextInt(letters.length()));
    }
    
    private void startGameTimer() {
        new Thread(() -> {
            try {
                while (timeRemaining.get() > 0 && gameInProgress.get()) {
                    Thread.sleep(1000);
                    Platform.runLater(() -> timeRemaining.set(timeRemaining.get() - 1));
                }
                
                if (gameInProgress.get()) {
                    Platform.runLater(this::endGame);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }
    
    public CompletableFuture<Boolean> submitAnswer(GameCategory category, String answer) {
        if (!gameInProgress.get() || answer == null || answer.trim().isEmpty()) {
            return CompletableFuture.completedFuture(false);
        }
        
        // Check if the answer starts with the current letter (case insensitive)
        if (!answer.trim().toUpperCase().startsWith(currentLetter.get())) {
            return CompletableFuture.completedFuture(false);
        }
        
        // Check if this category was already answered
        if (currentSession.getAnswers().containsKey(category.name())) {
            return CompletableFuture.completedFuture(false);
        }
        
        // Validate the word asynchronously
        return validationService.validateWordAsync(answer, category.name())
            .thenApplyAsync(validationResult -> {
                boolean isValid = validationResult.isValid();
                if (isValid) {
                    Platform.runLater(() -> {
                        currentSession.addAnswer(category.name(), answer);
                        currentSession.addToScore(10); // 10 points per valid answer
                        score.set(currentSession.getScore());
                        answers.get(category).set(answer);
                    });
                }
                return isValid;
            }, executorService);
    }
    
    public void endGame() {
        if (!gameInProgress.get()) {
            return;
        }
        
        gameInProgress.set(false);
        currentSession.setCompleted(true);
        
        // Update player stats
        currentPlayer.incrementGames();
        currentPlayer.addPoints(currentSession.getScore());
        
        // Save to database
        executorService.submit(() -> {
            playerRepository.save(currentPlayer);
            // Save game session to database if needed
        });
    }
    
    public void shutdown() {
        gameInProgress.set(false);
        validationService.shutdown();
        executorService.shutdown();
    }
    
    // Property getters
    public ReadOnlyIntegerProperty scoreProperty() {
        return score;
    }
    
    public ReadOnlyIntegerProperty timeRemainingProperty() {
        return timeRemaining;
    }
    
    public ReadOnlyBooleanProperty gameInProgressProperty() {
        return gameInProgress;
    }
    
    public StringProperty currentLetterProperty() {
        return currentLetter;
    }
    
    public ObservableMap<GameCategory, StringProperty> answersProperty() {
        return answers;
    }
    
    public ListProperty<GameCategory> categoriesProperty() {
        return categories;
    }
    
    public Player getCurrentPlayer() {
        return currentPlayer;
    }
    
    public GameSession getCurrentSession() {
        return currentSession;
    }
}
