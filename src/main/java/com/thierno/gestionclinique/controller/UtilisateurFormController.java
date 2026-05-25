package com.thierno.gestionclinique.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import com.thierno.gestionclinique.model.enums.Role;
import com.thierno.gestionclinique.service.AuthService;
import com.thierno.gestionclinique.service.impl.AuthServiceImpl;

import java.net.URL;
import java.util.ResourceBundle;

public class UtilisateurFormController implements Initializable {

    @FXML private TextField      nomField;
    @FXML private TextField      prenomField;
    @FXML private TextField      emailField;
    @FXML private PasswordField  passwordField;
    @FXML private ComboBox<Role> roleCombo;
    @FXML private Label          errorLabel;

    private Runnable onSaved;
    private final AuthService authService = new AuthServiceImpl();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        roleCombo.getItems().setAll(Role.values());
        roleCombo.setValue(Role.RECEPTIONNISTE);
    }

    public void setOnSaved(Runnable onSaved) { this.onSaved = onSaved; }

    @FXML
    private void handleSauvegarder() {
        errorLabel.setText("");
        try {
            authService.creerUtilisateur(
                    nomField.getText().trim(),
                    prenomField.getText().trim(),
                    emailField.getText().trim(),
                    passwordField.getText(),
                    roleCombo.getValue()
            );
            if (onSaved != null) onSaved.run();
            fermer();
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
        } catch (Exception e) {
            errorLabel.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML private void handleAnnuler() { fermer(); }

    private void fermer() {
        ((Stage) nomField.getScene().getWindow()).close();
    }
}