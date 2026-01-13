package test;

import vue.MainApp;
import javafx.application.Application;
import javafx.stage.Stage;

public class JeuMVC extends Application {
    @Override
    public void start(Stage primaryStage) {
        // Redirect to MainApp
        new MainApp().start(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}