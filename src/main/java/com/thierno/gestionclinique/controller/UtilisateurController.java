package com.thierno.gestionclinique.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import com.thierno.gestionclinique.model.Utilisateur;
import com.thierno.gestionclinique.repository.UtilisateurRepository;
import com.thierno.gestionclinique.repository.impl.UtilisateurRepositoryImpl;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class UtilisateurController implements Initializable {

    @FXML private TableView<Utilisateur>             utilisateursTable;
    @FXML private TableColumn<Utilisateur, String>   colNom;
    @FXML private TableColumn<Utilisateur, String>   colPrenom;
    @FXML private TableColumn<Utilisateur, String>   colEmail;
    @FXML private TableColumn<Utilisateur, String>   colRole;
    @FXML private TableColumn<Utilisateur, Boolean>  colActif;
    @FXML private TableColumn<Utilisateur, Void>     colActions;

    private final UtilisateurRepository utilisateurRepo = new UtilisateurRepositoryImpl();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();
        chargerUtilisateurs();
    }

    private void configurerColonnes() {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colRole.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getRole().name()));

        // Statut coloré
        colActif.setCellValueFactory(new PropertyValueFactory<>("actif"));
        colActif.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item ? "✅ Actif" : "❌ Inactif");
                setStyle(item
                        ? "-fx-text-fill:#16A34A;-fx-font-weight:bold;"
                        : "-fx-text-fill:#DC2626;-fx-font-weight:bold;");
            }
        });

        // Actions
        colActions.setCellFactory(col -> new TableCell<>() {
            final Button btnDesactiver = new Button("🔒");
            final HBox   box           = new HBox(6, btnDesactiver);
            {
                btnDesactiver.setStyle(
                        "-fx-background-color:#FEE2E2;-fx-background-radius:6;-fx-cursor:hand;");
                btnDesactiver.setOnAction(e -> {
                    Utilisateur u = getTableView().getItems().get(getIndex());
                    toggleActif(u);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                Utilisateur u = getTableView().getItems().get(getIndex());
                btnDesactiver.setText(u.isActif() ? "🔒 Désactiver" : "🔓 Activer");
                setGraphic(box);
            }
        });
    }

    private void chargerUtilisateurs() {
        utilisateursTable.setItems(
                FXCollections.observableArrayList(utilisateurRepo.findAll()));
    }

    @FXML
    private void handleAjouter() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/thierno/gestionclinique/views/utilisateur_form.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Nouvel Utilisateur");

            UtilisateurFormController ctrl = loader.getController();
            ctrl.setOnSaved(this::chargerUtilisateurs);
            stage.showAndWait();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void toggleActif(Utilisateur u) {
        String action = u.isActif() ? "désactiver" : "activer";
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Voulez-vous " + action + " ce compte ?");
        alert.setContentText(u.getNomComplet() + " — " + u.getRole().name());
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            u.setActif(!u.isActif());
            utilisateurRepo.update(u);
            chargerUtilisateurs();
        }
    }
}