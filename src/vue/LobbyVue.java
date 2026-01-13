package vue;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.List;
import java.util.Random;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

public class LobbyVue {
    private Stage stage;
    private BorderPane root;
    private ListView<String> playersList;
    private ListView<String> chatList;
    private TextField chatInput;
    private Button startButton;
    private Runnable onStartGame;
    private Runnable onBack;
    private boolean isHost;
    private List<CheckBox> categoryCheckboxes = new java.util.ArrayList<>();

    private final String CHALK_STYLE = "-fx-font-family: 'Chalkduster', 'Comic Sans MS'; -fx-text-fill: white;";
    private final String BACKGROUND_STYLE = "-fx-background-image: url('file:Image/background_chalkboard.jpg'); " +
            "-fx-background-size: cover; -fx-background-position: center center;";

    public LobbyVue(Stage stage, boolean isHost, Runnable onBack, Runnable onStartGame) {
        this.stage = stage;
        this.isHost = isHost;
        this.onBack = onBack;
        this.onStartGame = onStartGame;
        initUI();
    }

    private void initUI() {
        root = new BorderPane();
        root.setStyle(BACKGROUND_STYLE);

        // --- TOP: ESSENTIAL OPTIONS ---
        VBox topSection = new VBox(15);
        topSection.setPadding(new Insets(20));
        topSection.setAlignment(Pos.CENTER);

        Label title = new Label(isHost ? "CRÉER VOTRE PARTIE" : "REJOINDRE LA PARTIE");
        title.setStyle(CHALK_STYLE + " -fx-font-size: 32px;");

        HBox essentials = new HBox(30);
        essentials.setAlignment(Pos.CENTER);

        VBox nameBox = new VBox(5);
        Label nameLbl = new Label("Nom du Salon:");
        nameLbl.setStyle(CHALK_STYLE + " -fx-font-size: 14px;");
        TextField roomName = new TextField(isHost ? "Salon de " + System.getProperty("user.name") : "...");
        roomName.setEditable(isHost);
        roomName.setPrefWidth(200);
        nameBox.getChildren().addAll(nameLbl, roomName);

        VBox visibilityBox = new VBox(5);
        Label visLbl = new Label("Visibilité:");
        visLbl.setStyle(CHALK_STYLE + " -fx-font-size: 14px;");
        ToggleGroup visGroup = new ToggleGroup();
        RadioButton rbPublic = new RadioButton("Public ○");
        rbPublic.setToggleGroup(visGroup);
        rbPublic.setSelected(true);
        rbPublic.setStyle(CHALK_STYLE);
        RadioButton rbPrivate = new RadioButton("Privé ○");
        rbPrivate.setToggleGroup(visGroup);
        rbPrivate.setStyle(CHALK_STYLE);
        visibilityBox.getChildren().addAll(visLbl, new HBox(10, rbPublic, rbPrivate));

        essentials.getChildren().addAll(nameBox, visibilityBox);
        topSection.getChildren().addAll(title, essentials);
        root.setTop(topSection);

        // --- CENTER: GAME SETTINGS & PROGRESSIVE DISCLOSURE ---
        VBox centerSection = new VBox(20);
        centerSection.setPadding(new Insets(10, 40, 10, 40));
        centerSection.setAlignment(Pos.TOP_CENTER);

        // Settings Container (Glassmorphism look)
        VBox settingsContainer = new VBox(15);
        settingsContainer
                .setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 15; -fx-padding: 20;");
        settingsContainer.setMaxWidth(700);

        Label settingsTitle = new Label("⚙ PARAMÈTRES DE JEU");
        settingsTitle.setStyle(CHALK_STYLE + " -fx-font-size: 18px;");

        // Categories (Checkboxes)
        FlowPane categoriesPane = new FlowPane(10, 10);
        String[] cats = { "Prénom Fille", "Prénom Garçon", "Pays ou Ville", "Animal", "Fruit", "Légume", "Objet",
                "Métier" };
        for (String c : cats) {
            CheckBox cb = new CheckBox(c);
            cb.setSelected(true);
            cb.setStyle(CHALK_STYLE);
            cb.setDisable(!isHost);
            categoryCheckboxes.add(cb);
            categoriesPane.getChildren().add(cb);
        }

        // Time Limit
        HBox timeBox = new HBox(15);
        timeBox.setAlignment(Pos.CENTER_LEFT);
        Label timeLbl = new Label("Temps par manche: 60s");
        timeLbl.setStyle(CHALK_STYLE);
        Slider timeSlider = new Slider(30, 120, 60);
        timeSlider.setPrefWidth(200);
        timeSlider.setDisable(!isHost);
        timeSlider.valueProperty()
                .addListener((obs, old, val) -> timeLbl.setText("Temps par manche: " + val.intValue() + "s"));
        timeBox.getChildren().addAll(timeLbl, timeSlider);

        // Advanced Disclosure
        Button btnAdvanced = new Button("➕ Options Avancées");
        btnAdvanced.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #fab005; -fx-font-family: 'Comic Sans MS'; -fx-cursor: hand;");

        VBox advancedContent = new VBox(10);
        advancedContent.setVisible(false);
        advancedContent.setManaged(false);

        CheckBox cbAcceleration = new CheckBox("Accélération progressive 🎮");
        cbAcceleration.setStyle(CHALK_STYLE);
        CheckBox cbJokers = new CheckBox("Activer les Jokers ✅");
        cbJokers.setSelected(true);
        cbJokers.setStyle(CHALK_STYLE);
        advancedContent.getChildren().addAll(cbAcceleration, cbJokers);

        btnAdvanced.setOnAction(e -> {
            boolean visible = !advancedContent.isVisible();
            advancedContent.setVisible(visible);
            advancedContent.setManaged(visible);
            btnAdvanced.setText(visible ? "➖ Masquer Options" : "➕ Options Avancées");
        });

        settingsContainer.getChildren().addAll(settingsTitle, new Separator(), categoriesPane, timeBox, btnAdvanced,
                advancedContent);
        centerSection.getChildren().add(settingsContainer);
        root.setCenter(centerSection);

        // --- BOTTOM: SOCIAL / ACTIONS ---
        VBox bottomSection = new VBox(15);
        bottomSection.setPadding(new Insets(20));
        bottomSection.setAlignment(Pos.CENTER);

        HBox socialBox = new HBox(40);
        socialBox.setAlignment(Pos.CENTER);

        // Player Info & Code
        VBox infoBox = new VBox(10);
        String gameCode = generateCode();
        Label codeLbl = new Label("CODE: " + gameCode);
        codeLbl.setStyle(CHALK_STYLE + " -fx-font-size: 20px; -fx-text-fill: #fab005;");
        Button btnCopy = new Button("📋 Copier");
        btnCopy.setStyle(
                "-fx-background-color: rgba(255,255,255,0.2); -fx-text-fill: white; -fx-font-size: 10px; -fx-cursor: hand;");
        btnCopy.setOnAction(e -> {
            Clipboard clipboard = Clipboard.getSystemClipboard();
            ClipboardContent content = new ClipboardContent();
            content.putString(gameCode);
            clipboard.setContent(content);

            // Visual feedback
            String originalText = btnCopy.getText();
            btnCopy.setText("✅ Copié !");
            btnCopy.setDisable(true);
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ex) {
                }
                Platform.runLater(() -> {
                    btnCopy.setText(originalText);
                    btnCopy.setDisable(false);
                });
            }).start();
        });
        HBox codeBox = new HBox(10, codeLbl, btnCopy);
        codeBox.setAlignment(Pos.CENTER_LEFT);

        Label countLbl = new Label("👥 Joueurs: 1 / 8");
        countLbl.setStyle(CHALK_STYLE);

        playersList = new ListView<>();
        playersList.setPrefSize(200, 100);
        playersList.setStyle("-fx-background-color: rgba(0,0,0,0.4); -fx-control-inner-background: transparent;");

        infoBox.getChildren().addAll(codeBox, countLbl, playersList);

        // Chat
        VBox chatBox = new VBox(5);
        chatList = new ListView<>();
        chatList.setPrefSize(300, 100);
        chatList.setStyle("-fx-background-color: rgba(0,0,0,0.4); -fx-control-inner-background: transparent;");

        chatInput = new TextField();
        chatInput.setPromptText("Discutez ici...");
        chatInput.setOnAction(e -> sendChatMessage());

        chatBox.getChildren().addAll(new Label("💬 Chat Live"), chatList, chatInput);
        ((Label) chatBox.getChildren().get(0)).setStyle(CHALK_STYLE);

        socialBox.getChildren().addAll(infoBox, chatBox);

        // Final Actions
        HBox actions = new HBox(20);
        actions.setAlignment(Pos.CENTER);

        Button btnBack = createStyledButton("ANNULER", "#e74c3c");
        btnBack.setOnAction(e -> {
            if (onBack != null)
                onBack.run();
        });

        actions.getChildren().add(btnBack);
        if (isHost) {
            startButton = createStyledButton("LANCER LA PARTIE ⌛", "#27ae60");
            startButton.setOnAction(e -> {
                if (onStartGame != null)
                    onStartGame.run();
            });
            actions.getChildren().add(startButton);
        } else {
            Label waitingLbl = new Label("EN ATTENTE DE L'HÔTE...");
            waitingLbl.setStyle(CHALK_STYLE + " -fx-font-size: 18px; -fx-text-fill: #fab005;");
            actions.getChildren().add(waitingLbl);
        }
        bottomSection.getChildren().addAll(socialBox, actions);
        root.setBottom(bottomSection);
    }

    private String generateCode() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder();
        Random rnd = new Random();
        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(rnd.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private void sendChatMessage() {
        String msg = chatInput.getText().trim();
        if (!msg.isEmpty()) {
            chatList.getItems().add("Moi: " + msg);
            chatInput.clear();
            chatList.scrollTo(chatList.getItems().size() - 1);
        }
    }

    private Button createStyledButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                "-fx-font-family: 'Chalkduster', 'Comic Sans MS'; -fx-font-size: 16px; " +
                "-fx-padding: 10 30; -fx-background-radius: 25; -fx-cursor: hand;");
        return btn;
    }

    public void show() {
        if (stage.getScene() != null) {
            stage.getScene().setRoot(root);
        } else {
            stage.setScene(new Scene(root, 950, 750));
        }
        stage.show();
    }

    public void updatePlayers(List<String> players) {
        Platform.runLater(() -> {
            playersList.getItems().setAll(players);
        });
    }

    public List<String> getSelectedCategories() {
        List<String> selected = new java.util.ArrayList<>();
        for (CheckBox cb : categoryCheckboxes) {
            if (cb.isSelected()) {
                selected.add(cb.getText());
            }
        }
        return selected;
    }
}
