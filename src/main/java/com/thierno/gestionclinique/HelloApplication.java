package com.thierno.gestionclinique;

import com.thierno.gestionclinique.config.JpaConfig;
import com.thierno.gestionclinique.util.DataInitializer;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/thierno/gestionclinique/views/login.fxml")
        );
        Scene scene = new Scene(loader.load(), 800, 500);
        scene.getStylesheets().add(
                getClass().getResource("/com/thierno/gestionclinique/css/style.css").toExternalForm()
        );
        stage.setTitle("Clinique Médicale");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.show();

        DataInitializer.initialiser();
    }

    @Override
    public void stop() {
        JpaConfig.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}