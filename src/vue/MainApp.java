package vue;

import javafx.application.Application;
import javafx.stage.Stage;
import model.DatabaseService;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Init DB (creates tables if needed)
            DatabaseService.getInstance().connect();
        } catch (Exception e) {
            System.err.println("Database connection failed: " + e.getMessage());
            // Continue anyway for UI demonstration
        }

        try {
            BacMenuVue menu = new BacMenuVue(primaryStage);
            menu.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
