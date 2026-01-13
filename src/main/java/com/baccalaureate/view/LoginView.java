package com.baccalaureate.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.function.Consumer;

public class LoginView {
    private final VBox view;
    private final Consumer<String> onLoginHandler;

    public LoginView(Consumer<String> onLoginHandler) {
        this.onLoginHandler = onLoginHandler;
        this.view = createView();
    }

    private VBox createView() {
        VBox vbox = new VBox(20);
        vbox.setAlignment(Pos.CENTER);
        vbox.setPadding(new Insets(20));
        vbox.setStyle("-fx-background-color: #f5f5f5;");

        // Title
        Text title = new Text("Baccalaureate Game - لعبة الحروف");
        title.setFont(Font.font(24));
        
        // Subtitle
        Text subtitle = new Text("Enter your username to start playing");
        subtitle.setFont(Font.font(16));

        // Username input
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(300);
        usernameField.setStyle(
            "-fx-padding: 10;" +
            "-fx-font-size: 16px;" +
            "-fx-background-radius: 5;"
        );

        // Login button
        Button loginButton = new Button("Start Game");
        loginButton.setStyle(
            "-fx-background-color: #4CAF50;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 30;" +
            "-fx-background-radius: 5;"
        );
        
        loginButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            if (!username.isEmpty()) {
                onLoginHandler.accept(username);
            }
        });

        // Press Enter to login
        usernameField.setOnAction(e -> loginButton.fire());

        // Add all components to the VBox
        vbox.getChildren().addAll(
            title,
            subtitle,
            usernameField,
            loginButton
        );

        return vbox;
    }

    public VBox getView() {
        return view;
    }
}
