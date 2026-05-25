package com.thierno.gestionclinique.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import com.thierno.gestionclinique.model.SessionUtilisateur;
import com.thierno.gestionclinique.model.enums.Role;

import java.net.URL;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    @FXML private StackPane contentArea;
    @FXML private Label     userLabel;
    @FXML private Label     roleLabel;

    @FXML private Button btnAccueil;
    @FXML private Button btnPatients;
    @FXML private Button btnRendezVous;
    @FXML private Button btnConsultations;
    @FXML private Button btnFacturation;
    @FXML private Button btnUtilisateurs;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        userLabel.setText("👋 " + SessionUtilisateur.getNomComplet());
        roleLabel.setText("🔖 " + SessionUtilisateur.getRole().name());
        appliquerRestrictions();
        showAccueil();
    }


    private void appliquerRestrictions() {
        Role role = SessionUtilisateur.getRole();
        switch (role) {

            case ADMIN:
                // Tout accessible
                break;

            case MEDECIN:
                masquer(btnPatients);
                masquer(btnFacturation);
                masquer(btnUtilisateurs);
                break;

            case RECEPTIONNISTE:
                masquer(btnConsultations);
                masquer(btnUtilisateurs);
                break;
        }
    }


    private void masquer(Button btn) {
        btn.setVisible(false);
        btn.setManaged(false);
    }

    // ===== Navigation =====

    @FXML public void showAccueil() {
        chargerVue("/com/thierno/gestionclinique/views/accueil.fxml");
    }

    @FXML public void showPatients() {
        chargerVue("/com/thierno/gestionclinique/views/patients.fxml");
    }

    @FXML public void showRendezVous() {
        chargerVue("/com/thierno/gestionclinique/views/rendez_vous.fxml");
    }

    @FXML public void showConsultations() {
        chargerVue("/com/thierno/gestionclinique/views/consultations.fxml");
    }

    @FXML public void showFacturation() {
        chargerVue("/com/thierno/gestionclinique/views/facturation.fxml");
    }

    @FXML public void showUtilisateurs() {
        chargerVue("/com/thierno/gestionclinique/views/utilisateurs.fxml");
    }

    @FXML
    private void handleLogout() {
        try {
            SessionUtilisateur.fermer();
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/thierno/gestionclinique/views/login.fxml"));
            Scene scene = new Scene(loader.load(), 800, 500);
            scene.getStylesheets().add(
                    getClass().getResource("/com/thierno/gestionclinique/css/style.css").toExternalForm());
            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Clinique Médicale");
            stage.setResizable(false);
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void chargerVue(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node vue = loader.load();
            contentArea.getChildren().setAll(vue);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}