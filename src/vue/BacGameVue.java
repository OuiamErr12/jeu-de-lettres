package vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import model.BacGame;
import java.util.HashMap;
import java.util.Map;

public class BacGameVue {
    private Stage stage;
    private BacGame game;
    private StackPane root;
    private VBox mainContent;
    private Map<String, TextField> inputs = new HashMap<>();
    private Label letterLabel;
    private Label timerLabel;
    private Label scoreLabel;
    private Button validateButton;
    private Runnable onExit;
    private Map<String, Boolean> lastResults;
    private model.network.NetworkClient networkClient;
    private Map<String, String> otherPlayerScores = new java.util.TreeMap<>(); // pseudo -> score
    private VBox leaderboardBox;

    public BacGameVue(Stage stage, BacGame game, Runnable onExit) {
        this(stage, game, onExit, null);
    }

    public BacGameVue(Stage stage, BacGame game, Runnable onExit, model.network.NetworkClient client) {
        this.stage = stage;
        this.game = game;
        this.onExit = onExit;
        this.networkClient = client;
        initUI();
    }

    private void initUI() {
        root = new StackPane();
        // Chalkboard Background
        root.setStyle("-fx-background-image: url('file:Image/background_chalkboard.jpg'); " +
                "-fx-background-size: cover; " +
                "-fx-background-position: center center;");

        mainContent = new VBox();
        mainContent.setAlignment(Pos.CENTER);
        root.getChildren().add(mainContent);

        setupGameContent();
    }

    private void styleChalkButton(Button btn, String hoverColorHex) {
        String baseStyle = "-fx-font-size: 18px; -fx-font-family: 'Chalkduster', 'Comic Sans MS'; " +
                "-fx-text-fill: white; -fx-background-color: transparent; " +
                "-fx-border-color: white; -fx-border-width: 2; -fx-border-radius: 30; -fx-background-radius: 30; " +
                "-fx-padding: 8 30; -fx-cursor: hand;";

        String hoverStyle = "-fx-font-size: 18px; -fx-font-family: 'Chalkduster', 'Comic Sans MS'; " +
                "-fx-text-fill: " + hoverColorHex + "; -fx-background-color: rgba(255,255,255,0.1); " +
                "-fx-border-color: " + hoverColorHex
                + "; -fx-border-width: 2; -fx-border-radius: 30; -fx-background-radius: 30; " +
                "-fx-padding: 8 30; -fx-cursor: hand;";

        btn.setStyle(baseStyle);
        btn.setOnMouseEntered(e -> {
            if (!btn.isDisable())
                btn.setStyle(hoverStyle);
        });
        btn.setOnMouseExited(e -> {
            if (!btn.isDisable())
                btn.setStyle(baseStyle);
        });
    }

    public void show() {
        letterLabel.setText("Lettre: " + game.getCurrentLetter());

        int startDelay = model.GameConfig.getInstance().getConnectionDelay();
        if (startDelay > 0) {
            startCountdown(startDelay);
        } else {
            startGameDelayed();
        }

        if (stage.getScene() != null) {
            if (root.getScene() != null && root.getScene() != stage.getScene()) {
                root.getScene().setRoot(new Pane());
            }
            stage.getScene().setRoot(root);
        } else {
            stage.setScene(new Scene(root, 900, 750));
        }
        stage.setTitle("Baccalauréat - Jeu en cours");
        stage.show();
    }

    private void startCountdown(int seconds) {
        mainContent.setDisable(true);
        Label countdownLabel = new Label();
        countdownLabel
                .setStyle("-fx-font-size: 150px; -fx-text-fill: white; -fx-font-family: 'Chalkduster', 'Impact'; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 10, 0.5, 0, 0);");
        root.getChildren().add(countdownLabel);

        final int[] remaining = { seconds };
        javafx.animation.Timeline countdown = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(javafx.util.Duration.seconds(1), e -> {
                    remaining[0]--;
                    if (remaining[0] > 0) {
                        countdownLabel.setText(String.valueOf(remaining[0]));
                    } else if (remaining[0] == 0) {
                        countdownLabel.setText("GO !");
                        countdownLabel.setStyle(
                                "-fx-font-size: 150px; -fx-text-fill: #51cf66; -fx-font-family: 'Chalkduster', 'Impact';");
                    } else {
                        root.getChildren().remove(countdownLabel);
                        mainContent.setDisable(false);
                        startGameDelayed();
                    }
                }));
        countdownLabel.setText(String.valueOf(remaining[0]));
        countdown.setCycleCount(seconds + 2); // seconds + "GO" + removal
        countdown.play();
    }

    private void startGameDelayed() {
        int duration = model.GameConfig.getInstance().getRoundDuration();
        game.startTimer(duration, this::validerManche);
    }

    private void validerManche() {
        game.stopTimer();
        validateButton.setDisable(true);
        validateButton.setText("Validation...");

        Map<String, String> answers = new HashMap<>();
        inputs.forEach((cat, field) -> answers.put(cat, field.getText()));

        new Thread(() -> {
            Map<String, Boolean> results = game.validateAnswers(answers);
            this.lastResults = results; // Store for back button support

            // Calculate score and update state before showing UI
            int roundScore = 0;
            int mistakes = 0;
            for (Boolean valid : results.values()) {
                if (valid)
                    roundScore += 10;
                else
                    mistakes++;
            }

            // A. Apply time penalty for solo mode
            if (mistakes > 0) {
                game.applyTimePenalty(mistakes);
            }

            // C. Last second bonus: if answer submitted in last 5 seconds
            if (model.GameConfig.getInstance().isLastSecondBonusEnabled() && game.getTimeSeconds() <= 5) {
                roundScore += 15; // +15 bonus points
            }

            int finalRoundScore = roundScore;
            javafx.application.Platform.runLater(() -> {
                game.addToScore(finalRoundScore);

                // MULTIPLAYER: Send score to server
                if (networkClient != null) {
                    networkClient.sendMessage("SUBMIT:" + finalRoundScore);
                }

                validateButton.setDisable(false);
                validateButton.setText("VALIDER");
                showResults(results, finalRoundScore);
            });
        }).start();
    }

    private void showResults(Map<String, Boolean> results, int roundScore) {
        mainContent.getChildren().clear(); // Clear the game inputs

        VBox resultsBox = new VBox(20);
        resultsBox.setMaxWidth(600);
        resultsBox.setPadding(new Insets(30));
        resultsBox.setAlignment(Pos.CENTER);
        resultsBox.setStyle("-fx-background-color: rgba(0, 0, 0, 0.4); " +
                "-fx-border-color: white; -fx-border-width: 3; -fx-border-radius: 15; " +
                "-fx-background-radius: 15;");

        Label title = new Label("BILAN DE LA MANCHE");
        title.setStyle(
                "-fx-font-size: 35px; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-family: 'Chalkduster', 'Comic Sans MS';");

        VBox details = new VBox(10);
        details.setAlignment(Pos.CENTER_LEFT);

        for (Map.Entry<String, Boolean> entry : results.entrySet()) {
            HBox line = new HBox(10);
            line.setAlignment(Pos.CENTER_LEFT);

            Label catLabel = new Label(entry.getKey() + ":");
            catLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: white; -fx-font-family: 'Comic Sans MS';");

            Label statusLabel = new Label(entry.getValue() ? "VALIDE (+10)" : "NON TROUVÉ / INCORRECT");
            statusLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: " + (entry.getValue() ? "#51cf66" : "#ff6b6b")
                    + "; -fx-font-family: 'Comic Sans MS'; -fx-font-weight: bold;");

            line.getChildren().addAll(catLabel, statusLabel);
            details.getChildren().add(line);
        }

        Label roundScoreLbl = new Label("SCORE DE LA MANCHE: +" + roundScore);
        roundScoreLbl.setStyle(
                "-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #51cf66; -fx-font-family: 'Comic Sans MS';");

        Label totalScoreLbl = new Label("SCORE TOTAL: " + game.getScore());
        totalScoreLbl.setStyle(
                "-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #ffd43b; -fx-font-family: 'Comic Sans MS'; -fx-padding: 10 0 0 0;");

        HBox actions = new HBox(20);
        actions.setAlignment(Pos.CENTER);
        actions.setPadding(new Insets(20, 0, 0, 0));

        Button btnNext = new Button("Manche Suivante");
        styleChalkButton(btnNext, "#51cf66");
        btnNext.setOnAction(e -> launchWheelForNextRound());

        Button btnQuit = new Button("Quitter");
        styleChalkButton(btnQuit, "#ff6b6b");
        btnQuit.setOnAction(e -> onExit.run());

        actions.getChildren().addAll(btnNext, btnQuit);

        leaderboardBox = new VBox(5);
        if (networkClient != null) {
            refreshLeaderboard();
        }

        resultsBox.getChildren().addAll(title, new Separator(), details, roundScoreLbl, totalScoreLbl, actions);
        if (networkClient != null) {
            resultsBox.getChildren().add(5, new Separator());
            resultsBox.getChildren().add(6, leaderboardBox);
        }
        mainContent.getChildren().add(resultsBox);

        // Check if game is over (session timer)
        if (game.sessionTimerDisplayProperty().get().equals("00:00")) {
            Label overLbl = new Label("TEMPS ÉCOULÉ ! PARTIE TERMINÉE");
            overLbl.setStyle("-fx-font-size: 24px; -fx-text-fill: #ff6b6b; -fx-font-weight: bold; -fx-padding: 10;");
            resultsBox.getChildren().add(3, overLbl);
            btnNext.setDisable(true);
        }

        // Ensure scene is correctly sized when displaying results
        if (stage.getScene() != null) {
            // Detach root if it belongs to another scene to avoid "already set as root"
            // error
            if (root.getScene() != null && root.getScene() != stage.getScene()) {
                root.getScene().setRoot(new Pane()); // Dummy root to detach
            }
            stage.getScene().setRoot(root);
        } else {
            stage.setScene(new Scene(root, 900, 750));
        }
    }

    private void launchWheelForNextRound() {
        WheelVue wheel = new WheelVue(stage,
                letter -> !game.isLetterUsed(letter),
                () -> showResults(lastResults, 0), // BACK leads to the results we just saw
                letter -> {
                    game.setCurrentLetter(letter);
                    // Create a fresh view for the next round to ensure clean state
                    BacGameVue nextRound = new BacGameVue(stage, game, onExit, networkClient);
                    nextRound.show();
                });
        wheel.show();
    }

    private void setupGameContent() {
        // Container for content - Transparent with white border (Chalk box)
        VBox contentBox = new VBox(15);
        contentBox.setMaxWidth(850);
        contentBox.setPadding(new Insets(30));
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setStyle("-fx-background-color: rgba(0, 0, 0, 0.3); " +
                "-fx-border-color: white; -fx-border-width: 3; -fx-border-radius: 15; " +
                "-fx-background-radius: 15;");

        // Header
        HBox header = new HBox(20); // Slightly reduced spacing
        header.setAlignment(Pos.CENTER);

        letterLabel = new Label("Lettre: " + game.getCurrentLetter());
        letterLabel.setMinWidth(Region.USE_PREF_SIZE);
        letterLabel.setStyle(
                "-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-family: 'Comic Sans MS';");

        timerLabel = new Label("Manche: 60");
        timerLabel.setMinWidth(Region.USE_PREF_SIZE);
        timerLabel.setStyle(
                "-fx-font-size: 18px; -fx-text-fill: #ff6b6b; -fx-font-weight: bold; -fx-font-family: 'Comic Sans MS';");
        timerLabel.textProperty().bind(javafx.beans.binding.Bindings.concat("Manche: ", game.timerDisplayProperty()));

        Label sessionTimerLabel = new Label("Session: 10:00");
        sessionTimerLabel.setMinWidth(Region.USE_PREF_SIZE);
        sessionTimerLabel.setStyle(
                "-fx-font-size: 18px; -fx-text-fill: #fab005; -fx-font-weight: bold; -fx-font-family: 'Comic Sans MS';");
        sessionTimerLabel.textProperty()
                .bind(javafx.beans.binding.Bindings.concat("Session: ", game.sessionTimerDisplayProperty()));

        scoreLabel = new Label("Score: 0");
        scoreLabel.setMinWidth(Region.USE_PREF_SIZE);
        scoreLabel.setStyle(
                "-fx-font-size: 18px; -fx-text-fill: #51cf66; -fx-font-weight: bold; -fx-font-family: 'Comic Sans MS';");
        scoreLabel.textProperty().bind(javafx.beans.binding.Bindings.concat("Score: ", game.scoreDisplayProperty()));

        header.getChildren().addAll(letterLabel, timerLabel, sessionTimerLabel, scoreLabel);

        // Joker button
        Button jokerBtn = new Button("🃏 JOKER (" + game.getJokersRemaining() + ")");
        jokerBtn.setMinWidth(Region.USE_PREF_SIZE);
        styleChalkButton(jokerBtn, "#fab005");
        if (game.getJokersRemaining() <= 0)
            jokerBtn.setDisable(true);

        jokerBtn.setOnAction(e -> {
            if (game.getJokersRemaining() > 0) {
                // Find first empty field
                for (Map.Entry<String, TextField> entry : inputs.entrySet()) {
                    if (entry.getValue().getText().trim().isEmpty()) {
                        String hint = game.getHint(entry.getKey());
                        entry.getValue().setText(hint);
                        game.useJoker();
                        game.applyJokerPenalty();
                        jokerBtn.setText("🃏 JOKER (" + game.getJokersRemaining() + ")");
                        if (game.getJokersRemaining() == 0)
                            jokerBtn.setDisable(true);
                        break;
                    }
                }
            }
        });
        header.getChildren().add(jokerBtn);

        // Grid for inputs
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);

        int row = 0;
        inputs.clear();
        for (String cat : game.getCategories()) {
            Label catLabel = new Label(cat + ":");
            catLabel.setStyle(
                    "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-family: 'Comic Sans MS';");

            TextField field = new TextField();
            field.setStyle(
                    "-fx-font-size: 16px; -fx-background-radius: 10; -fx-background-color: rgba(255, 255, 255, 0.9); -fx-font-family: 'Comic Sans MS';");
            field.setPrefWidth(250);

            inputs.put(cat, field);
            grid.add(catLabel, 0, row);
            grid.add(field, 1, row);
            row++;
        }

        // Action Buttons - Chalk Style
        validateButton = new Button("VALIDER");
        styleChalkButton(validateButton, "#51cf66");
        validateButton.setPrefWidth(200);
        validateButton.setOnAction(e -> validerManche());

        Button backButton = new Button("Abandonner");
        styleChalkButton(backButton, "#ff6b6b");
        backButton.setOnAction(e -> {
            game.stopTimer();
            onExit.run();
        });

        contentBox.getChildren().addAll(header, new Separator(), grid, new Separator(), validateButton, backButton);
        mainContent.getChildren().add(contentBox);
    }

    public void updateOtherPlayerScore(String pseudo, String score) {
        otherPlayerScores.put(pseudo, score);
        javafx.application.Platform.runLater(this::refreshLeaderboard);
    }

    private void refreshLeaderboard() {
        if (leaderboardBox == null)
            return;
        leaderboardBox.getChildren().clear();

        Label lbTitle = new Label("🏆 CLASSEMENT LIVE");
        lbTitle.setStyle("-fx-font-family: 'Chalkduster'; -fx-text-fill: #fab005; -fx-font-size: 16px;");
        leaderboardBox.getChildren().add(lbTitle);

        otherPlayerScores.forEach((pseudo, score) -> {
            Label l = new Label(pseudo + " : " + score + " pts");
            l.setStyle("-fx-text-fill: white; -fx-font-family: 'Comic Sans MS'; -fx-font-size: 14px;");
            leaderboardBox.getChildren().add(l);
        });

        if (otherPlayerScores.isEmpty()) {
            Label l = new Label("En attente des autres joueurs...");
            l.setStyle("-fx-text-fill: #adb5bd; -fx-font-style: italic; -fx-font-family: 'Comic Sans MS';");
            leaderboardBox.getChildren().add(l);
        }
    }
}
