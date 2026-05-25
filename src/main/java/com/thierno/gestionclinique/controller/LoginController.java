package com.thierno.gestionclinique.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import com.thierno.gestionclinique.service.AuthService;
import com.thierno.gestionclinique.service.impl.AuthServiceImpl;

public class LoginController {

    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;

    private final AuthService authService = new AuthServiceImpl();

    @FXML
    private void handleLogin() {
        String email    = emailField.getText().trim();
        String password = passwordField.getText();

        errorLabel.setText("");

        if (email.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs.");
            return;
        }

        boolean succes = authService.connecter(email, password);

        if (succes) {
            ouvrirDashboard();
        } else {
            showError("Email ou mot de passe incorrect.");
            passwordField.clear();
        }
    }

    private void ouvrirDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/thierno/gestionclinique/views/dashboard.fxml")
            );
            Scene scene = new Scene(loader.load(), 1100, 700);
            scene.getStylesheets().add(
                    getClass().getResource("/com/thierno/gestionclinique/css/style.css").toExternalForm()
            );
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Teranga-Santé — Dashboard");
            stage.setResizable(true);
            stage.centerOnScreen();
        } catch (Exception e) {
            showError("Erreur lors du chargement du dashboard.");
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
    }
}