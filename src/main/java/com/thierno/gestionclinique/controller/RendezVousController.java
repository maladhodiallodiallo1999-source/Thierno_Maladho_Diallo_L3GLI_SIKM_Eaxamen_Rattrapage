package com.thierno.gestionclinique.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import com.thierno.gestionclinique.model.RendezVous;
import com.thierno.gestionclinique.model.enums.StatutRendezVous;
import com.thierno.gestionclinique.service.RendezVousService;
import com.thierno.gestionclinique.service.impl.RendezVousServiceImpl;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class RendezVousController implements Initializable {

    @FXML private TableView<RendezVous>           rdvTable;
    @FXML private TableColumn<RendezVous, String> colDate;
    @FXML private TableColumn<RendezVous, String> colHeure;
    @FXML private TableColumn<RendezVous, String> colPatient;
    @FXML private TableColumn<RendezVous, String> colMedecin;
    @FXML private TableColumn<RendezVous, String> colMotif;
    @FXML private TableColumn<RendezVous, String> colStatut;
    @FXML private TableColumn<RendezVous, Void>   colActions;

    private final RendezVousService rdvService = new RendezVousServiceImpl();
    private final DateTimeFormatter dateFmt    = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DateTimeFormatter heureFmt   = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();
        chargerTous();
    }

    private void configurerColonnes() {
        colDate.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getDateHeure().format(dateFmt)));
        colHeure.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getDateHeure().format(heureFmt)));
        colPatient.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getPatient().getNomComplet()));
        colMedecin.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getMedecin().getNomComplet()));
        colMotif.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("motif"));
        colStatut.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getStatut().name()));

        // Couleur du statut
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle(switch (item) {
                    case "PROGRAMME" -> "-fx-text-fill: #2563EB; -fx-font-weight: bold;";
                    case "TERMINE"   -> "-fx-text-fill: #16A34A; -fx-font-weight: bold;";
                    case "ANNULE"    -> "-fx-text-fill: #DC2626; -fx-font-weight: bold;";
                    default -> "";
                });
            }
        });

        // Colonne Actions
        colActions.setCellFactory(col -> new TableCell<>() {
            final Button btnModifier = new Button("✏️");
            final Button btnAnnuler  = new Button("❌");
            final HBox   box         = new HBox(6, btnModifier, btnAnnuler);

            {
                btnModifier.setStyle("-fx-background-color:#DBEAFE;-fx-background-radius:6;-fx-cursor:hand;");
                btnAnnuler.setStyle("-fx-background-color:#FEE2E2;-fx-background-radius:6;-fx-cursor:hand;");

                btnModifier.setOnAction(e -> {
                    RendezVous rdv = getTableView().getItems().get(getIndex());
                    ouvrirFormulaire(rdv);
                });
                btnAnnuler.setOnAction(e -> {
                    RendezVous rdv = getTableView().getItems().get(getIndex());
                    confirmerAnnulation(rdv);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                RendezVous rdv = getTableView().getItems().get(getIndex());
                // Désactiver les boutons si RDV terminé ou annulé
                boolean actif = rdv.getStatut() == StatutRendezVous.PROGRAMME;
                btnModifier.setDisable(!actif);
                btnAnnuler.setDisable(!actif);
                setGraphic(box);
            }
        });
    }

    @FXML private void handleTous()              { chargerTous(); }
    @FXML private void handleFiltrerAujourdhui() { chargerAujourdhui(); }
    @FXML private void handleAjouter()           { ouvrirFormulaire(null); }

    private void chargerTous() {
        rdvTable.setItems(FXCollections.observableArrayList(rdvService.listerTous()));
    }

    private void chargerAujourdhui() {
        rdvTable.setItems(FXCollections.observableArrayList(
                rdvService.getRendezVousDuJour()));
    }

    private void ouvrirFormulaire(RendezVous rdv) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/thierno/gestionclinique/views/rendez_vous_form.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(rdv == null ? "Nouveau Rendez-vous" : "Modifier Rendez-vous");

            RendezVousFormController ctrl = loader.getController();
            ctrl.setRendezVous(rdv);
            ctrl.setOnSaved(this::chargerTous);
            stage.showAndWait();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void confirmerAnnulation(RendezVous rdv) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Annulation");
        alert.setHeaderText("Annuler le rendez-vous ?");
        alert.setContentText("Patient : " + rdv.getPatient().getNomComplet());
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            rdvService.annuler(rdv.getId());
            chargerTous();
        }
    }
}