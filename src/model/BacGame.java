package model;

import java.util.*;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class BacGame {
    private List<String> categories;
    private char currentLetter;
    private WordValidationService validator;
    private Timeline timer;
    private int timeSeconds;
    private int sessionSeconds; // Global session timer
    private int roundCount = 0;
    private StringProperty timerDisplay = new SimpleStringProperty("60");
    private StringProperty sessionTimerDisplay = new SimpleStringProperty("10:00");
    private Set<Character> usedLetters = new HashSet<>();
    private GameConfig config = GameConfig.getInstance();
    private int jokersRemaining = 3;

    public BacGame() {
        this.validator = new WordValidationService();
        this.categories = new ArrayList<>();
        // Load default categories from DB
        List<Categorie> dbCats = DatabaseService.getInstance().getAllCategories();
        for (Categorie c : dbCats) {
            categories.add(c.getNom());
        }
        this.sessionSeconds = config.getTotalGameDuration();
        updateSessionDisplay();
    }

    private void updateSessionDisplay() {
        int m = sessionSeconds / 60;
        int s = sessionSeconds % 60;
        sessionTimerDisplay.set(String.format("%02d:%02d", m, s));
    }

    public void startNewRound() {
        roundCount++;
        generateRandomLetter();
    }

    private void generateRandomLetter() {
        Random r = new Random();
        this.currentLetter = (char) ('A' + r.nextInt(26));
    }

    public char getCurrentLetter() {
        return currentLetter;
    }

    public void setCurrentLetter(char letter) {
        this.currentLetter = letter;
        this.usedLetters.add(Character.toUpperCase(letter));
    }

    public boolean isLetterUsed(char letter) {
        return usedLetters.contains(Character.toUpperCase(letter));
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> newCats) {
        this.categories = newCats;
    }

    public Map<String, Boolean> validateAnswers(Map<String, String> answers) {
        Map<String, Boolean> results = new HashMap<>();
        for (Map.Entry<String, String> entry : answers.entrySet()) {
            String cat = entry.getKey();
            String word = entry.getValue();

            if (word == null || word.trim().isEmpty()) {
                results.put(cat, false);
                continue;
            }

            // Check if starts with correct letter
            if (Character.toUpperCase(word.charAt(0)) != currentLetter) {
                results.put(cat, false);
                continue;
            }

            // Validate existence
            boolean valid = validator.validateWord(word, cat);
            results.put(cat, valid);
        }
        return results;
    }

    // Timer Logic
    public void startTimer(int seconds, Runnable onFinished) {
        // Apply acceleration if enabled
        if (config.isAccelerationEnabled() && roundCount > config.getRoundsForAcceleration()) {
            seconds = (int) (seconds * Math.pow(0.9, (roundCount - config.getRoundsForAcceleration())));
            if (seconds < 10)
                seconds = 10; // Floor
        }

        this.timeSeconds = seconds;
        if (timer != null)
            timer.stop();

        timer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            timeSeconds--;
            sessionSeconds--; // Global timer also decreases

            timerDisplay.set(String.valueOf(timeSeconds));
            updateSessionDisplay();

            if (timeSeconds <= 0 || sessionSeconds <= 0) {
                timer.stop();
                if (onFinished != null)
                    onFinished.run();
            }
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    public void applyTimePenalty(int mistakes) {
        int penalty = mistakes * config.getPenaltyPerMistake();
        this.sessionSeconds -= penalty;
        if (this.sessionSeconds < 0)
            this.sessionSeconds = 0;
        updateSessionDisplay();
    }

    public int getTimeSeconds() {
        return timeSeconds;
    }

    public void stopTimer() {
        if (timer != null)
            timer.stop();
    }

    public void applyJokerPenalty() {
        this.timeSeconds -= 10;
        if (this.timeSeconds < 0)
            this.timeSeconds = 0;
        this.timerDisplay.set(String.valueOf(timeSeconds));
    }

    public int getJokersRemaining() {
        return jokersRemaining;
    }

    public void useJoker() {
        if (jokersRemaining > 0)
            jokersRemaining--;
    }

    public String getHint(String category) {
        String targetCat = category.toLowerCase();
        // Try to find a word in local file starting with currentLetter and matching
        // category if possible
        try (java.util.Scanner scanner = new java.util.Scanner(new java.io.File("liste-mot.txt"))) {
            List<String> perfectMatches = new ArrayList<>();
            List<String> letterMatches = new ArrayList<>();
            String lStr = String.valueOf(currentLetter).toUpperCase();

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isEmpty() || !line.contains(";"))
                    continue;
                String[] parts = line.split(";");
                String word = parts[0].trim();
                String cat = parts[1].trim().toLowerCase();

                if (word.toUpperCase().startsWith(lStr)) {
                    letterMatches.add(word);
                    // Try to match or contains category
                    if (targetCat.contains(cat) || cat.contains(targetCat)) {
                        perfectMatches.add(word);
                    }
                }
            }

            if (!perfectMatches.isEmpty()) {
                return perfectMatches.get(new Random().nextInt(perfectMatches.size()));
            }
            if (!letterMatches.isEmpty()) {
                return letterMatches.get(new Random().nextInt(letterMatches.size()));
            }
        } catch (Exception e) {
            System.err.println("Hint lookup failed: " + e.getMessage());
        }

        // Fallback names/words (Full words)
        String l = String.valueOf(currentLetter).toUpperCase();
        if (targetCat.contains("prénom")) {
            if (l.equals("A"))
                return "Alexandre";
            if (l.equals("B"))
                return "Benoit";
            if (l.equals("C"))
                return "Camille";
            return l + "mael";
        }
        if (targetCat.contains("pays") || targetCat.contains("ville")) {
            if (l.equals("A"))
                return "Algérie";
            if (l.equals("P"))
                return "Paris";
            return l + "atagonie";
        }
        if (targetCat.contains("animal")) {
            if (l.equals("A"))
                return "Aigle";
            if (l.equals("L"))
                return "Lion";
            return l + "apin";
        }
        if (targetCat.contains("métier")) {
            return l + "béniste";
        }

        return l + "xxx"; // Still better than "X..." as it looks like a placeholder for a word
    }

    private int score = 0;
    private StringProperty scoreDisplay = new SimpleStringProperty("0");

    public int getScore() {
        return score;
    }

    public void addToScore(int points) {
        this.score += points;
        this.scoreDisplay.set(String.valueOf(score));
    }

    public StringProperty scoreDisplayProperty() {
        return scoreDisplay;
    }

    public StringProperty timerDisplayProperty() {
        return timerDisplay;
    }

    public StringProperty sessionTimerDisplayProperty() {
        return sessionTimerDisplay;
    }
}
