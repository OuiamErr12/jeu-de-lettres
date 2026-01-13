package vue;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.BacGame;
import model.DatabaseService;
import model.network.NetworkServer;
import model.network.NetworkClient;
import model.network.GameNetworkListener;
import javafx.animation.ScaleTransition;
import javafx.util.Duration;

public class BacMenuVue {
    private Stage stage;
    private NetworkServer activeServer;
    private BacGameVue activeGameVue;
    private model.network.NetworkClient activeClient;
    // Shared background style
    private final String BACKGROUND_STYLE = "-fx-background-image: url('file:Image/background_chalkboard.jpg'); " +
            "-fx-background-size: cover; " +
            "-fx-background-position: center center;";

    public BacMenuVue(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        showWelcomeScreen();
    }

    private void showWelcomeScreen() {
        BorderPane root = new BorderPane();
        root.setStyle(BACKGROUND_STYLE);

        VBox content = new VBox(30);
        content.setAlignment(Pos.CENTER);

        // Main Title
        Label title = new Label("JEU DE LETTRES");
        title.setStyle("-fx-font-size: 70px; -fx-font-weight: bold; -fx-text-fill: white; " +
                "-fx-font-family: 'Chalkduster', 'Impact', 'Comic Sans MS', sans-serif; " +
                "-fx-effect: dropshadow(gaussian, black, 2, 1.0, 0, 0);");

        // Play Button (Chalk style - Pill shape)
        Button playBtn = createChalkButton("JOUER");
        playBtn.setOnAction(e -> showMainMenu());

        content.getChildren().addAll(title, playBtn);
        root.setCenter(content);

        Scene scene = new Scene(root, 900, 600);
        stage.setScene(scene);
        stage.setTitle("Jeu de Lettres - Accueil");
        stage.show();
    }

    private void showMainMenu() {
        BorderPane root = new BorderPane();
        root.setStyle(BACKGROUND_STYLE);

        // Title
        Label title = new Label("JEU DE LETTRES");
        // Increased bottom padding to 100 to clear space before the list, matched font
        // to Welcome Screen
        title.setStyle("-fx-font-size: 50px; -fx-font-weight: bold; -fx-text-fill: white; -fx-padding: 30 0 180 0; " +
                "-fx-font-family: 'Chalkduster', 'Impact', 'Comic Sans MS', sans-serif; " +
                "-fx-effect: dropshadow(gaussian, black, 2, 1.0, 0, 0);");
        BorderPane.setAlignment(title, Pos.CENTER);
        root.setTop(title);

        // Center Container: Scrollable Vertical Column
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        VBox modeContainer = new VBox(20);
        modeContainer.setAlignment(Pos.CENTER);
        modeContainer.setPadding(new javafx.geometry.Insets(20));
        modeContainer.setStyle("-fx-background-color: transparent;");

        // 1. JOUER EN SOLO
        Button btnSolo = createGameModeButton("👤  JOUER EN SOLO");
        btnSolo.setOnAction(e -> startSolo());

        // 2. CRÉER PARTIE MULTIJOUEUR
        Button btnHost = createGameModeButton("🏠  CRÉER PARTIE MULTIJOUEUR");
        btnHost.setOnAction(e -> startHost());

        // 3. REJOINDRE UNE PARTIE
        Button btnJoin = createGameModeButton("🌐  REJOINDRE UNE PARTIE");
        btnJoin.setOnAction(e -> startClient());

        // 4. CONSULTER STATISTIQUES
        Button btnStats = createGameModeButton("📊  CONSULTER STATISTIQUES");
        btnStats.setOnAction(e -> showStatistics());

        // 5. CONFIGURER TIMER
        Button btnTimer = createGameModeButton("⏱  CONFIGURER TIMER");
        btnTimer.setOnAction(e -> configureTimer());

        modeContainer.getChildren().addAll(btnSolo, btnHost, btnJoin, btnStats, btnTimer);
        scrollPane.setContent(modeContainer);

        root.setCenter(scrollPane);

        // Back Button (Bottom Left)
        Button btnBack = new Button("⬅ Précédent");
        String backStyle = "-fx-font-size: 20px; -fx-font-family: 'Chalkduster', 'Comic Sans MS'; " +
                "-fx-text-fill: white; -fx-background-color: transparent; " +
                "-fx-border-color: white; -fx-border-width: 2; -fx-border-radius: 15; -fx-background-radius: 15; " +
                "-fx-padding: 8 20; -fx-cursor: hand;";

        String backHoverStyle = "-fx-font-size: 20px; -fx-font-family: 'Chalkduster', 'Comic Sans MS'; " +
                "-fx-text-fill: #333333; -fx-background-color: rgba(255,255,255,0.8); " +
                "-fx-border-color: white; -fx-border-width: 2; -fx-border-radius: 15; -fx-background-radius: 15; " +
                "-fx-padding: 8 20; -fx-cursor: hand;";

        btnBack.setStyle(backStyle);
        btnBack.setOnMouseEntered(e -> btnBack.setStyle(backHoverStyle));
        btnBack.setOnMouseExited(e -> btnBack.setStyle(backStyle));

        btnBack.setOnAction(e -> showWelcomeScreen());

        HBox bottomBox = new HBox(btnBack);
        bottomBox.setAlignment(Pos.BOTTOM_LEFT);
        bottomBox.setPadding(new javafx.geometry.Insets(20));

        root.setBottom(bottomBox);

        stage.getScene().setRoot(root);
    }

    // ... (Existing helper methods) ...

    // --- Action Methods ---

    // New Placeholder Methods for the Diagram Use Cases
    private void configureTimer() {
        BorderPane configRoot = new BorderPane();
        configRoot.setStyle(BACKGROUND_STYLE);

        VBox container = new VBox(20);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new javafx.geometry.Insets(40));
        container.setStyle("-fx-background-color: rgba(0,0,0,0.6); -fx-background-radius: 20;");
        container.setMaxWidth(700);
        container.setMaxHeight(600);

        Label title = new Label("CONFIGURATION GLOBALE");
        title.setStyle("-fx-font-size: 32px; -fx-font-family: 'Chalkduster'; -fx-text-fill: white;");

        GridPane grid = new GridPane();
        grid.setHgap(30);
        grid.setVgap(20);
        grid.setAlignment(Pos.CENTER);

        model.GameConfig config = model.GameConfig.getInstance();

        // A. SOLO SETTINGS
        addConfigRow(grid, 0, "Durée Totale Partie:",
                createChoiceBox(java.util.Arrays.asList("5 min", "10 min", "15 min"),
                        (config.getTotalGameDuration() / 60) + " min",
                        val -> config.setTotalGameDuration(Integer.parseInt(val.split(" ")[0]) * 60)));

        addConfigRow(grid, 1, "Temps par Manche (s):",
                createSlider(30, 120, config.getRoundDuration(), val -> config.setRoundDuration(val.intValue())));

        addConfigRow(grid, 2, "Pénalité Erreur (s):",
                createSlider(0, 20, config.getPenaltyPerMistake(), val -> config.setPenaltyPerMistake(val.intValue())));

        CheckBox accCheck = new CheckBox("Accélération Progressive");
        accCheck.setSelected(config.isAccelerationEnabled());
        accCheck.setStyle("-fx-text-fill: white; -fx-font-family: 'Comic Sans MS'; -fx-font-size: 16px;");
        accCheck.setOnAction(e -> config.setAccelerationEnabled(accCheck.isSelected()));
        grid.add(accCheck, 0, 3, 2, 1);

        CheckBox bonusCheck = new CheckBox("Bonus 'Dernière Seconde'");
        bonusCheck.setSelected(config.isLastSecondBonusEnabled());
        bonusCheck.setStyle("-fx-text-fill: white; -fx-font-family: 'Comic Sans MS'; -fx-font-size: 16px;");
        bonusCheck.setOnAction(e -> config.setLastSecondBonusEnabled(bonusCheck.isSelected()));
        grid.add(bonusCheck, 0, 4, 2, 1);

        // B. MULTIPLAYER SETTINGS - Removed from UI but stays 3s by default

        Button btnSave = createChalkButton("ENREGISTRER");
        btnSave.setOnAction(e -> showMainMenu());

        container.getChildren().addAll(title, new Separator(), grid, new Separator(), btnSave);
        configRoot.setCenter(container);

        // Back Button (Bottom Left)
        Button btnBack = new Button("⬅ Précédent");
        String backStyle = "-fx-font-size: 20px; -fx-font-family: 'Chalkduster', 'Comic Sans MS'; " +
                "-fx-text-fill: white; -fx-background-color: transparent; " +
                "-fx-border-color: white; -fx-border-width: 2; -fx-border-radius: 15; -fx-background-radius: 15; " +
                "-fx-padding: 8 20; -fx-cursor: hand;";

        String backHoverStyle = "-fx-font-size: 20px; -fx-font-family: 'Chalkduster', 'Comic Sans MS'; " +
                "-fx-text-fill: #333333; -fx-background-color: rgba(255,255,255,0.8); " +
                "-fx-border-color: white; -fx-border-width: 2; -fx-border-radius: 15; -fx-background-radius: 15; " +
                "-fx-padding: 8 20; -fx-cursor: hand;";

        btnBack.setStyle(backStyle);
        btnBack.setOnMouseEntered(e -> btnBack.setStyle(backHoverStyle));
        btnBack.setOnMouseExited(e -> btnBack.setStyle(backStyle));
        btnBack.setOnAction(e -> showMainMenu());

        HBox bottomBox = new HBox(btnBack);
        bottomBox.setAlignment(Pos.BOTTOM_LEFT);
        bottomBox.setPadding(new javafx.geometry.Insets(20));
        configRoot.setBottom(bottomBox);

        stage.getScene().setRoot(configRoot);
    }

    private void addConfigRow(GridPane grid, int row, String labelText, javafx.scene.Node control) {
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-text-fill: white; -fx-font-family: 'Comic Sans MS'; -fx-font-size: 18px;");
        grid.add(lbl, 0, row);
        grid.add(control, 1, row);
    }

    private ComboBox<String> createChoiceBox(java.util.List<String> options, String current,
            java.util.function.Consumer<String> onSelect) {
        ComboBox<String> cb = new ComboBox<>(javafx.collections.FXCollections.observableArrayList(options));
        cb.setValue(current);
        cb.setOnAction(e -> onSelect.accept(cb.getValue()));
        cb.setStyle("-fx-font-family: 'Comic Sans MS';");
        return cb;
    }

    private Slider createSlider(int min, int max, int current, java.util.function.Consumer<Double> onUpdate) {
        Slider slider = new Slider(min, max, current);
        slider.setShowTickLabels(true);
        slider.setShowTickMarks(true);
        slider.valueProperty().addListener((obs, oldV, newV) -> onUpdate.accept(newV.doubleValue()));
        slider.setPrefWidth(200);
        return slider;
    }

    private void showStatistics() {
        BorderPane statsRoot = new BorderPane();
        statsRoot.setStyle(BACKGROUND_STYLE);

        VBox container = new VBox(25);
        container.setAlignment(Pos.TOP_CENTER);
        container.setPadding(new javafx.geometry.Insets(30));
        container.setStyle("-fx-background-color: rgba(0,0,0,0.7); -fx-background-radius: 20;");
        container.setMaxWidth(800);
        container.setMaxHeight(700);

        Label title = new Label("📊 VOS STATISTIQUES");
        title.setStyle("-fx-font-size: 32px; -fx-font-family: 'Chalkduster'; -fx-text-fill: white;");

        // 1. KPI Boxes
        HBox kpiBox = new HBox(20);
        kpiBox.setAlignment(Pos.CENTER);
        kpiBox.getChildren().addAll(
                createStatBox("47", "PARTIES"),
                createStatBox("68%", "VICTOIRES"),
                createStatBox("15h32", "TEMPS JEU"));

        // 2. Progression
        VBox progBox = new VBox(10);
        progBox.setAlignment(Pos.CENTER_LEFT);
        Label progTitle = new Label("📈 PROGRESSION MENSUELLE");
        progTitle.setStyle("-fx-font-size: 18px; -fx-text-fill: #fab005; -fx-font-family: 'Chalkduster';");

        HBox chart = new HBox(20);
        chart.setAlignment(Pos.CENTER_LEFT);
        chart.getChildren().addAll(
                createMonthBar("Jan", 0.6),
                createMonthBar("Fév", 0.9),
                createMonthBar("Mar", 0.75));
        progBox.getChildren().addAll(progTitle, chart);

        // 3. Badges
        VBox badgeSection = new VBox(10);
        badgeSection.setAlignment(Pos.CENTER_LEFT);
        Label badgeTitle = new Label("🏅 BADGES (3/12 débloqués)");
        badgeTitle.setStyle("-fx-font-size: 18px; -fx-text-fill: #51cf66; -fx-font-family: 'Chalkduster';");

        FlowPane badges = new FlowPane(15, 10);
        badges.getChildren().addAll(
                createBadgeItem("✅ Maître des villes"),
                createBadgeItem("✅ Rapide comme l'éclair"),
                createBadgeItem("✅ Vocabulaire étendu"),
                createBadgeItem("⏳ ..."));
        badgeSection.getChildren().addAll(badgeTitle, badges);

        // 4. Records
        VBox recordSection = new VBox(10);
        recordSection.setAlignment(Pos.CENTER_LEFT);
        Label recordTitle = new Label("🔥 RECORDS PERSONNELS");
        recordTitle.setStyle("-fx-font-size: 18px; -fx-text-fill: #ff6b6b; -fx-font-family: 'Chalkduster';");

        VBox records = new VBox(5);
        records.getChildren().addAll(
                new Label("• 25 lettres trouvées (record historique)"),
                new Label("• 1.2s de réponse moyenne (rapidité)"),
                new Label("• 487 pts accumulés (meilleur score)"));
        records.getChildren().forEach(
                n -> n.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-family: 'Comic Sans MS';"));
        recordSection.getChildren().addAll(recordTitle, records);

        // 5. Buttons
        HBox actions = new HBox(15);
        actions.setAlignment(Pos.CENTER);
        Button btnDetails = createMiniChalkButton("DÉTAILS");
        btnDetails.setOnAction(e -> showDetailedStats());

        Button btnShare = createMiniChalkButton("PARTAGER");
        btnShare.setOnAction(e -> {
            javafx.scene.input.Clipboard clipboard = javafx.scene.input.Clipboard.getSystemClipboard();
            javafx.scene.input.ClipboardContent content = new javafx.scene.input.ClipboardContent();
            content.putString(
                    "Mes stats sur Baccalauréat+ : 47 parties, 68% de victoires ! Records : 25 lettres / 487 pts.");
            clipboard.setContent(content);

            btnShare.setText("✅ COPIÉ !");
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ex) {
                }
                javafx.application.Platform.runLater(() -> btnShare.setText("PARTAGER"));
            }).start();
        });

        actions.getChildren().addAll(btnDetails, btnShare);

        container.getChildren().addAll(title, new Separator(), kpiBox, progBox, badgeSection, recordSection,
                new Separator(), actions);
        statsRoot.setCenter(container);

        // Back Button
        Button btnBack = new Button("⬅ Précédent");
        String backStyle = "-fx-font-size: 20px; -fx-font-family: 'Chalkduster', 'Comic Sans MS'; -fx-text-fill: white; "
                +
                "-fx-background-color: transparent; -fx-border-color: white; -fx-border-width: 2; -fx-border-radius: 15; "
                +
                "-fx-padding: 8 20; -fx-cursor: hand;";
        btnBack.setStyle(backStyle);
        btnBack.setOnAction(e -> showMainMenu());
        HBox bottom = new HBox(btnBack);
        bottom.setPadding(new javafx.geometry.Insets(20));
        statsRoot.setBottom(bottom);

        stage.getScene().setRoot(statsRoot);
    }

    private VBox createStatBox(String value, String label) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new javafx.geometry.Insets(15));
        box.setStyle("-fx-border-color: white; -fx-border-width: 2; -fx-border-radius: 10; -fx-min-width: 120;");

        Label valLbl = new Label(value);
        valLbl.setStyle(
                "-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-family: 'Comic Sans MS';");
        Label labLbl = new Label(label);
        labLbl.setStyle("-fx-font-size: 14px; -fx-text-fill: #ced4da; -fx-font-family: 'Comic Sans MS';");

        box.getChildren().addAll(valLbl, labLbl);
        return box;
    }

    private HBox createMonthBar(String month, double percent) {
        HBox hb = new HBox(10);
        hb.setAlignment(Pos.CENTER_LEFT);
        Label mLbl = new Label(month);
        mLbl.setStyle("-fx-text-fill: white; -fx-min-width: 40; -fx-font-family: 'Comic Sans MS';");
        ProgressBar pb = new ProgressBar(percent);
        pb.setPrefWidth(100);
        pb.setStyle("-fx-accent: #fab005;");
        hb.getChildren().addAll(mLbl, pb);
        return hb;
    }

    private Label createBadgeItem(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: white; -fx-background-color: rgba(255,255,255,0.1); -fx-padding: 5 15; " +
                "-fx-background-radius: 20; -fx-font-family: 'Comic Sans MS';");
        return l;
    }

    private Button createMiniChalkButton(String text) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: transparent; -fx-border-color: white; -fx-text-fill: white; " +
                "-fx-font-family: 'Chalkduster'; -fx-font-size: 14px; -fx-border-radius: 10; -fx-padding: 5 20; -fx-cursor: hand;");
        return btn;
    }

    private void exportResults() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Export");
        alert.setHeaderText(null);
        alert.setContentText("Les résultats ont été exportés vers 'resultats.csv'.");
        alert.showAndWait();
    }

    // Creates the big flat chalk buttons for Game Modes (same style as JOUER but
    // wider)
    private Button createGameModeButton(String text) {
        Button btn = new Button(text);

        // Same style as JOUER but tailored for the list - Fixed width 600px to fit long
        // text
        String baseStyle = "-fx-font-size: 24px; -fx-font-family: 'Chalkduster', 'Comic Sans MS'; " +
                "-fx-text-fill: white; -fx-background-color: transparent; " +
                "-fx-border-color: white; -fx-border-width: 4; -fx-border-radius: 50; -fx-background-radius: 50; " +
                "-fx-padding: 15 40; -fx-cursor: hand; -fx-min-width: 600px; -fx-max-width: 600px;";

        String hoverStyle = "-fx-font-size: 24px; -fx-font-family: 'Chalkduster', 'Comic Sans MS'; " +
                "-fx-text-fill: #333333; -fx-background-color: rgba(255,255,255,0.8); " +
                "-fx-border-color: white; -fx-border-width: 4; -fx-border-radius: 50; -fx-background-radius: 50; " +
                "-fx-padding: 15 40; -fx-cursor: hand; -fx-min-width: 600px; -fx-max-width: 600px;";

        btn.setStyle(baseStyle);
        applyButtonAnimations(btn, baseStyle, hoverStyle);

        return btn;
    }

    private Button createChalkButton(String text) {
        Button btn = new Button(text);

        String baseStyle = "-fx-font-size: 35px; -fx-font-family: 'Chalkduster', 'Comic Sans MS'; " +
                "-fx-text-fill: white; -fx-background-color: transparent; " +
                "-fx-border-color: white; -fx-border-width: 4; -fx-border-radius: 50; -fx-background-radius: 50; " +
                "-fx-padding: 10 60; -fx-cursor: hand;";

        String hoverStyle = "-fx-font-size: 35px; -fx-font-family: 'Chalkduster', 'Comic Sans MS'; " +
                "-fx-text-fill: #333333; -fx-background-color: rgba(255,255,255,0.8); " +
                "-fx-border-color: white; -fx-border-width: 4; -fx-border-radius: 50; -fx-background-radius: 50; " +
                "-fx-padding: 10 60; -fx-cursor: hand;";

        btn.setStyle(baseStyle);
        applyButtonAnimations(btn, baseStyle, hoverStyle);

        return btn;
    }

    private void applyButtonAnimations(Button btn, String baseStyle, String hoverStyle) {
        // 1. Animation de survol (Tactile)
        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(200), btn);
        scaleIn.setToX(1.15);
        scaleIn.setToY(1.15);

        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(200), btn);
        scaleOut.setToX(1.0);
        scaleOut.setToY(1.0);

        btn.setOnMouseEntered(e -> {
            btn.setStyle(hoverStyle);
            scaleIn.playFromStart();
        });
        btn.setOnMouseExited(e -> {
            btn.setStyle(baseStyle);
            scaleOut.playFromStart();
        });

        // 2. Animation de pulsation continue (Idle)
        ScaleTransition breathe = new ScaleTransition(Duration.seconds(1.2), btn);
        breathe.setFromX(1.0);
        breathe.setFromY(1.0);
        breathe.setToX(1.06);
        breathe.setToY(1.06);
        breathe.setCycleCount(ScaleTransition.INDEFINITE);
        breathe.setAutoReverse(true);
        breathe.play();
    }

    private void startSolo() {
        WheelVue wheel = new WheelVue(stage, letter -> true, this::showMainMenu, letter -> {
            BacGame game = new BacGame();
            game.setCurrentLetter(letter);
            BacGameVue gameVue = new BacGameVue(stage, game, this::show);
            gameVue.show();
        });
        wheel.show();
    }

    private void startHost() {
        showPseudoInput("CRÉER UNE PARTIE", "Hôte", null, (pseudo, ip) -> {
            if (activeServer != null)
                activeServer.stopServer();
            activeServer = new NetworkServer();
            activeServer.startServer();

            // Store lobby in a final/effectively final way for the onStartGame callback
            final LobbyVue[] lobbyRef = new LobbyVue[1];
            lobbyRef[0] = new LobbyVue(stage, true, () -> {
                if (activeServer != null)
                    activeServer.stopServer();
                showMainMenu();
            }, () -> {
                // Host spins the wheel before starting for everyone
                WheelVue wheel = new WheelVue(stage, letter -> true, () -> lobbyRef[0].show(), letter -> {
                    activeServer.startGame(letter, lobbyRef[0].getSelectedCategories());
                });
                wheel.show();
            });

            LobbyVue lobby = lobbyRef[0];

            try {
                activeClient = new NetworkClient("localhost", new GameNetworkListener() {
                    @Override
                    public void onMessageReceived(String message) {
                        if (message.startsWith("PLAYER_LIST:")) {
                            String[] p = message.substring(12).split(",");
                            lobby.updatePlayers(java.util.Arrays.asList(p));
                        }
                    }

                    @Override
                    public void onGameStarted(char letter, String categories) {
                        javafx.application.Platform.runLater(() -> {
                            BacGame game = new BacGame();
                            game.setCurrentLetter(letter);
                            game.setCategories(java.util.Arrays.asList(categories.split(",")));
                            activeGameVue = new BacGameVue(stage, game, () -> show(), activeClient);
                            activeGameVue.show();
                        });
                    }

                    @Override
                    public void onScoreUpdate(String pseudo, String score) {
                        if (activeGameVue != null) {
                            javafx.application.Platform
                                    .runLater(() -> activeGameVue.updateOtherPlayerScore(pseudo, score));
                        }
                    }

                    @Override
                    public void onGameFinished(String results) {
                    }
                });
                activeClient.connect(pseudo);
                lobby.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void startClient() {
        showPseudoInput("REJOINDRE UNE PARTIE", "Joueur" + (int) (Math.random() * 100), "localhost", (pseudo, ip) -> {
            try {
                LobbyVue lobby = new LobbyVue(stage, false, this::showMainMenu, null);
                activeClient = new NetworkClient(ip, new GameNetworkListener() {
                    @Override
                    public void onMessageReceived(String message) {
                        if (message.startsWith("PLAYER_LIST:")) {
                            String[] p = message.substring(12).split(",");
                            lobby.updatePlayers(java.util.Arrays.asList(p));
                        }
                    }

                    @Override
                    public void onGameStarted(char letter, String categories) {
                        javafx.application.Platform.runLater(() -> {
                            BacGame game = new BacGame();
                            game.setCurrentLetter(letter);
                            game.setCategories(java.util.Arrays.asList(categories.split(",")));
                            activeGameVue = new BacGameVue(stage, game, () -> show(), activeClient);
                            activeGameVue.show();
                        });
                    }

                    @Override
                    public void onScoreUpdate(String pseudo, String score) {
                        if (activeGameVue != null) {
                            javafx.application.Platform
                                    .runLater(() -> activeGameVue.updateOtherPlayerScore(pseudo, score));
                        }
                    }

                    @Override
                    public void onGameFinished(String results) {
                        System.out.println("GAME OVER: " + results);
                    }
                });
                activeClient.connect(pseudo);
                lobby.show();
            } catch (Exception e) {
                showThemedError(
                        "Impossible de rejoindre la partie. Vérifiez que l'hôte a bien créé le salon et que l'adresse/code est correct.\n\n(Erreur: "
                                + e.getMessage() + ")");
            }
        });
    }

    private void showPseudoInput(String titleText, String defaultPseudo, String defaultIp,
            java.util.function.BiConsumer<String, String> onConfirm) {
        BorderPane root = new BorderPane();
        root.setStyle(BACKGROUND_STYLE);

        VBox content = new VBox(30);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new javafx.geometry.Insets(50));

        Label title = new Label(titleText);
        title.setStyle("-fx-font-size: 40px; -fx-font-family: 'Chalkduster', 'Comic Sans MS'; -fx-text-fill: white;");

        VBox inputs = new VBox(15);
        inputs.setAlignment(Pos.CENTER);
        inputs.setPadding(new javafx.geometry.Insets(20));
        inputs.setMaxWidth(400);

        TextField pseudoField = new TextField(defaultPseudo);
        styleThemedField(pseudoField, "Votre Pseudo");

        TextField ipField = null;
        if (defaultIp != null) {
            ipField = new TextField("");
            styleThemedField(ipField, "Code de la partie (ex: ABC123)");
            if (defaultIp.equals("localhost")) {
                ipField.setPromptText("Adresse IP ou Code");
                ipField.setText("localhost");
            }
        }

        final TextField finalIpField = ipField;

        Button btnConfirm = createChalkButton("VALIDER");
        btnConfirm.setMinWidth(250);
        btnConfirm.setOnAction(e -> {
            String pseudo = pseudoField.getText().trim();
            String ip = (finalIpField != null) ? finalIpField.getText().trim() : "localhost";
            if (!pseudo.isEmpty()) {
                onConfirm.accept(pseudo, ip);
            }
        });

        Button btnBack = new Button("ANNULER");
        btnBack.setStyle("-fx-background-color: transparent; -fx-text-fill: #ff6b6b; -fx-font-size: 18px; " +
                "-fx-font-family: 'Comic Sans MS'; -fx-cursor: hand;");
        btnBack.setOnAction(e -> showMainMenu());

        inputs.getChildren().add(pseudoField);
        if (ipField != null)
            inputs.getChildren().add(ipField);

        content.getChildren().addAll(title, inputs, btnConfirm, btnBack);
        root.setCenter(content);

        stage.getScene().setRoot(root);
    }

    private void styleThemedField(TextField field, String prompt) {
        field.setPromptText(prompt);
        field.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-text-fill: white; " +
                "-fx-font-size: 20px; -fx-font-family: 'Comic Sans MS'; -fx-border-color: white; " +
                "-fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10;");
    }

    private void manageCategories() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Ajouter Catégorie");
        dialog.setContentText("Nom de la catégorie:");
        dialog.showAndWait().ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                DatabaseService.getInstance().addCategory(name);
            }
        });
    }

    private void manageConfig() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Configuration");
        alert.setHeaderText("Paramètres API");
        alert.setContentText("Ici on paramètre l'URL de l'API externe.");
        alert.show();
    }

    private void showDetailedStats() {
        BorderPane rootPane = new BorderPane();
        rootPane.setStyle(BACKGROUND_STYLE);

        VBox container = new VBox(20);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new javafx.geometry.Insets(40));
        container.setStyle(
                "-fx-background-color: rgba(0,0,0,0.7); -fx-background-radius: 20; -fx-border-color: white; -fx-border-width: 2;");
        container.setMaxWidth(700);

        Label title = new Label("DÉTAILS PAR CATÉGORIE");
        title.setStyle("-fx-font-size: 28px; -fx-font-family: 'Chalkduster'; -fx-text-fill: #fab005;");

        GridPane grid = new GridPane();
        grid.setHgap(40);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);

        int r = 0;
        grid.add(createHeaderLabel("CATÉGORIE"), 0, r);
        grid.add(createHeaderLabel("RÉUSSITE"), 1, r);
        grid.add(createHeaderLabel("TEMPS MOY."), 2, r);
        r++;

        addDetailRow(grid, r++, "Prénoms", "85%", "2.4s");
        addDetailRow(grid, r++, "Pays", "72%", "3.1s");
        addDetailRow(grid, r++, "Animaux", "90%", "1.8s");
        addDetailRow(grid, r++, "Métiers", "45%", "5.2s");
        addDetailRow(grid, r++, "Objets", "66%", "3.5s");

        Button btnBack = createMiniChalkButton("RETOUR");
        btnBack.setOnAction(e -> showStatistics());

        container.getChildren().addAll(title, new Separator(), grid, new Separator(), btnBack);
        rootPane.setCenter(container);

        stage.getScene().setRoot(rootPane);
    }

    private void addDetailRow(GridPane grid, int r, String cat, String rate, String time) {
        grid.add(createDetailLabel(cat, "white"), 0, r);
        grid.add(createDetailLabel(rate, "#51cf66"), 1, r);
        grid.add(createDetailLabel(time, "#fab005"), 2, r);
    }

    private Label createHeaderLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-family: 'Chalkduster'; -fx-font-size: 16px; -fx-text-fill: #ced4da;");
        return l;
    }

    private Label createDetailLabel(String text, String color) {
        Label l = new Label(text);
        l.setStyle("-fx-font-family: 'Comic Sans MS'; -fx-font-size: 18px; -fx-text-fill: " + color + ";");
        return l;
    }

    private void showThemedError(String message) {
        BorderPane root = new BorderPane();
        root.setStyle(BACKGROUND_STYLE);

        VBox content = new VBox(30);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new javafx.geometry.Insets(50));

        Label errorIcon = new Label("❌");
        errorIcon.setStyle("-fx-font-size: 80px;");

        Label title = new Label("ERREUR DE CONNEXION");
        title.setStyle("-fx-font-size: 40px; -fx-font-family: 'Chalkduster', 'Comic Sans MS'; -fx-text-fill: #ff6b6b;");

        Label msgLabel = new Label(message);
        msgLabel.setStyle(
                "-fx-font-size: 20px; -fx-font-family: 'Comic Sans MS'; -fx-text-fill: white; -fx-text-alignment: center;");
        msgLabel.setWrapText(true);
        msgLabel.setMaxWidth(600);

        Button btnBack = createChalkButton("RETOUR");
        btnBack.setMinWidth(250);
        btnBack.setStyle(btnBack.getStyle() + " -fx-border-color: #ff6b6b; -fx-text-fill: #ff6b6b;");
        btnBack.setOnAction(e -> showMainMenu());

        content.getChildren().addAll(errorIcon, title, msgLabel, btnBack);
        root.setCenter(content);

        javafx.application.Platform.runLater(() -> {
            stage.getScene().setRoot(root);
        });
    }
}
