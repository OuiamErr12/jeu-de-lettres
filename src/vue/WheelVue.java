package vue;

import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Random;
import java.util.function.Consumer;

public class WheelVue {

    private Stage stage;
    private Consumer<Character> onLetterSelected;
    private java.util.function.Predicate<Character> isLetterAllowed;
    private RotateTransition rotateTransition;
    private Group wheelGroup;
    private Button spinBtn;
    private Text hubText;
    private javafx.animation.PauseTransition finalPause;
    private Runnable onBack;
    private static final int SECTORS = 26;
    private static final double RADIUS = 230; // Increased radius for more space
    private static final double SECTOR_ANGLE = 360.0 / SECTORS;

    public WheelVue(Stage stage, java.util.function.Predicate<Character> isLetterAllowed,
            Runnable onBack, Consumer<Character> onLetterSelected) {
        this.stage = stage;
        this.isLetterAllowed = isLetterAllowed;
        this.onBack = onBack;
        this.onLetterSelected = onLetterSelected;
    }

    public void show() {
        BorderPane root = new BorderPane();
        // Use the same background as BacMenuVue (Chalkboard)
        root.setStyle("-fx-background-image: url('file:Image/background_chalkboard.jpg'); " +
                "-fx-background-size: cover; " +
                "-fx-background-position: center center;");

        // Top message - Matched to Main Menu Font
        Label message = new Label("Tirage d'une lettre");
        message.setStyle("-fx-font-size: 50px; -fx-font-weight: bold; -fx-text-fill: white; " +
                "-fx-font-family: 'Chalkduster', 'Impact', 'Comic Sans MS', sans-serif; " +
                "-fx-effect: dropshadow(gaussian, black, 2, 1.0, 0, 0);");
        StackPane topPane = new StackPane(message);
        topPane.setPadding(new javafx.geometry.Insets(40));
        root.setTop(topPane);

        // Center: The Wheel
        wheelGroup = createWheel();

        // Pointer (Triangle at the top)
        Polygon pointer = new Polygon();
        pointer.getPoints().addAll(
                0.0, 0.0,
                20.0, -40.0,
                -20.0, -40.0);
        pointer.setFill(Color.WHITE); // White pointer
        pointer.setTranslateY(-(RADIUS + 10)); // Position at top
        pointer.setEffect(new DropShadow(5, Color.BLACK));
        pointer.setStroke(Color.WHITE);
        pointer.setStrokeWidth(2);

        // Center Button/Hub (The "?")
        Circle hub = new Circle(80, Color.WHITE); // Hub size 80
        hub.setEffect(new DropShadow(5, Color.BLACK));

        hubText = new Text("?");
        hubText.setFont(Font.font("Comic Sans MS", javafx.scene.text.FontWeight.BOLD, 70));
        hubText.setFill(Color.BLACK);
        hubText.setBoundsType(javafx.scene.text.TextBoundsType.VISUAL);

        StackPane centerHub = new StackPane(hub, hubText);
        centerHub.setAlignment(Pos.CENTER);

        // Combine wheel parts
        StackPane wheelStack = new StackPane(wheelGroup, centerHub);
        wheelStack.setAlignment(Pos.CENTER);

        StackPane mainArea = new StackPane(wheelStack, pointer);
        mainArea.setAlignment(Pos.CENTER);

        root.setCenter(mainArea);

        // Bottom Area: Spin Button (Center) & Back Button (Left)
        StackPane bottomPane = new StackPane();
        bottomPane.setPadding(new javafx.geometry.Insets(30));

        // Spin Button
        spinBtn = new Button("LANCEZ LA ROUE");
        String baseStyle = "-fx-font-size: 25px; -fx-font-family: 'Chalkduster', 'Comic Sans MS'; " +
                "-fx-text-fill: white; -fx-background-color: transparent; " +
                "-fx-border-color: white; -fx-border-width: 4; -fx-border-radius: 50; -fx-background-radius: 50; " +
                "-fx-padding: 10 50; -fx-cursor: hand;";
        String hoverStyle = "-fx-font-size: 25px; -fx-font-family: 'Chalkduster', 'Comic Sans MS'; " +
                "-fx-text-fill: #333333; -fx-background-color: rgba(255,255,255,0.8); " +
                "-fx-border-color: white; -fx-border-width: 4; -fx-border-radius: 50; -fx-background-radius: 50; " +
                "-fx-padding: 10 50; -fx-cursor: hand;";

        spinBtn.setStyle(baseStyle);
        spinBtn.setOnMouseEntered(e -> {
            if (!spinBtn.isDisable())
                spinBtn.setStyle(hoverStyle);
        });
        spinBtn.setOnMouseExited(e -> {
            if (!spinBtn.isDisable())
                spinBtn.setStyle(baseStyle);
        });
        spinBtn.setOnAction(e -> {
            spinBtn.setDisable(true);
            hubText.setText("?"); // Reset hub text
            spinWheel();
        });

        // Back Button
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
        btnBack.setOnAction(e -> {
            if (onBack != null)
                onBack.run();
        });

        // Add to StackPane
        bottomPane.getChildren().add(spinBtn);
        StackPane.setAlignment(spinBtn, Pos.CENTER);

        bottomPane.getChildren().add(btnBack);
        StackPane.setAlignment(btnBack, Pos.CENTER_LEFT);

        root.setBottom(bottomPane);

        Scene scene = new Scene(root, 900, 750); // Increased height for larger wheel
        stage.setScene(scene);
        stage.setTitle("Roue de la Fortune");
        stage.show();
    }

    private Group createWheel() {
        Group group = new Group();

        // Outer rim - Transparent with WHITE border for chalkboard
        Circle outer = new Circle(RADIUS, Color.TRANSPARENT);
        outer.setStroke(Color.WHITE);
        outer.setStrokeWidth(4);
        outer.setEffect(new DropShadow(5, Color.BLACK));
        group.getChildren().add(outer);

        // Sectors
        for (int i = 0; i < SECTORS; i++) {
            char letter = (char) ('A' + i);
            double angle = i * SECTOR_ANGLE;

            // Separator lines - WHITE
            // "Les trais qui sépare les lettres... doivent être en demi"
            // Start at the RIM (-RADIUS) and go inwards only a specific amount, not to
            // center (0).
            // Line from (0, -RADIUS) down to (0, -RADIUS + length)
            double lineLength = 100; // Length of the tick mark
            Line line = new Line(0, -RADIUS, 0, -RADIUS + lineLength);
            line.setStroke(Color.WHITE);
            line.setStrokeWidth(2);
            line.getTransforms().add(new Rotate(angle + SECTOR_ANGLE / 2, 0, 0));
            group.getChildren().add(line);

            Text text = new Text(String.valueOf(letter));
            text.setFont(Font.font("Comic Sans MS", javafx.scene.text.FontWeight.BOLD, 36));
            text.setFill(Color.WHITE);

            double textAngle = i * SECTOR_ANGLE;
            double distFromCenter = 210; // Slightly further in for better fit (Rim is 230)

            // 1. Center the letter horizontally at the top of the wheel (x = -width/2)
            // 2. Position it at the requested distance (y = -distFromCenter)
            // 3. Add a small vertical correction (y + height/4) for optical centering
            double textWidth = text.getLayoutBounds().getWidth();
            double textHeight = text.getLayoutBounds().getHeight();

            text.setX(-textWidth / 2);
            text.setY(-distFromCenter + textHeight / 4);

            // Add rotation transform around the wheel center (0,0)
            Rotate rotate = new Rotate(textAngle, 0, 0);
            text.getTransforms().add(rotate);

            group.getChildren().add(text);

            // Decoration dot - WHITE
            Circle dot = new Circle(3, Color.WHITE);
            dot.setStroke(Color.web("#b71c1c")); // Dark red border for dot
            dot.setStrokeWidth(1);
            dot.setTranslateY(-RADIUS);
            dot.getTransforms().add(new Rotate(angle + SECTOR_ANGLE / 2, 0, RADIUS));
            group.getChildren().add(dot);
        }

        return group;
    }

    private void spinWheel() {
        Random random = new Random();

        // Random spin: minimum 5 turns + random angle
        double rotations = 5 + random.nextInt(5);
        double targetAngle = 360 * rotations + random.nextInt(360);

        // Ensure we land nicely on a sector?
        // Actually, let's just snap to sector center visually if we want, or map
        // precision.
        // Let's map whatever angle to the nearest letter.

        rotateTransition = new RotateTransition(Duration.seconds(4), wheelGroup);
        rotateTransition.setByAngle(targetAngle);
        rotateTransition.setInterpolator(Interpolator.SPLINE(0.1, 0.1, 0.4, 1.0)); // Slow down at end

        rotateTransition.setOnFinished(e -> {
            // Calculate landed letter
            // After rotation finished, getRotate() already reflects the end state
            double totalRotation = wheelGroup.getRotate();

            // Normalize to 0-360 carefully
            double normalized = totalRotation % 360;
            if (normalized < 0)
                normalized += 360;

            // The pointer is at the top (angle 0).
            // The letters rotate clockwise, so the letter at the top is at (360 - rot) in
            // wheel coords.
            double effectiveAngle = (360 - normalized) % 360;

            // Since sectors are centered at i * SECTOR_ANGLE,
            // the sector i spans [i*SA - SA/2, i*SA + SA/2].
            // To find 'i', we add halfSector and divide by SA.
            double halfSector = SECTOR_ANGLE / 2.0;
            double adjustedAngle = (effectiveAngle + halfSector) % 360;

            // Landing on a line check
            double diffFromLine = Math.min(adjustedAngle % SECTOR_ANGLE, SECTOR_ANGLE - (adjustedAngle % SECTOR_ANGLE));
            if (diffFromLine < 1.0) {
                hubText.setText("!");
                hubText.setFill(Color.RED);

                // Allow re-spin after a tiny pause to show the "!"
                javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(Duration.seconds(2));
                pause.setOnFinished(ev -> {
                    hubText.setText("?");
                    hubText.setFill(Color.BLACK);
                    spinBtn.setDisable(false);
                });
                pause.play();
                return;
            }

            int index = (int) (adjustedAngle / SECTOR_ANGLE);
            if (index < 0)
                index = 0;
            if (index >= SECTORS)
                index = 25;

            final char selectedLetter = (char) ('A' + index);

            // CHECK: Is this letter allowed? (e.g. not repeated)
            if (isLetterAllowed != null && !isLetterAllowed.test(selectedLetter)) {
                hubText.setText("X");
                hubText.setFill(Color.RED);

                javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(Duration.seconds(2));
                pause.setOnFinished(ev -> {
                    hubText.setText("?");
                    hubText.setFill(Color.BLACK);
                    spinBtn.setDisable(false);
                });
                pause.play();
                return;
            }

            // Visual feedback: Show the letter in the central hub in green
            hubText.setText(String.valueOf(selectedLetter));
            hubText.setFill(Color.GREEN);

            // Transition to game after 1.5s
            finalPause = new javafx.animation.PauseTransition(Duration.seconds(1.5));
            finalPause.setOnFinished(ev -> {
                onLetterSelected.accept(selectedLetter);
            });
            finalPause.play();
        });

        rotateTransition.play();
    }
}
