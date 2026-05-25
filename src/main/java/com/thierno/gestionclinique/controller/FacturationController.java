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
import com.thierno.gestionclinique.model.Facture;
import com.thierno.gestionclinique.model.enums.ModePaiement;
import com.thierno.gestionclinique.model.enums.StatutPaiement;
import com.thierno.gestionclinique.service.FactureService;
import com.thierno.gestionclinique.service.impl.FactureServiceImpl;
import com.thierno.gestionclinique.util.PdfUtil;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.ResourceBundle;

public class FacturationController implements Initializable {

    @FXML private TableView<Facture>           factureTable;
    @FXML private TableColumn<Facture, String> colDate;
    @FXML private TableColumn<Facture, String> colPatient;
    @FXML private TableColumn<Facture, String> colMontant;
    @FXML private TableColumn<Facture, String> colMode;
    @FXML private TableColumn<Facture, String> colStatut;
    @FXML private TableColumn<Facture, Void>   colActions;

    private final FactureService    factureService = new FactureServiceImpl();
    private final DateTimeFormatter fmt            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();
        chargerTous();
    }

    private void configurerColonnes() {
        colDate.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getDateFacture().format(fmt)));
        colPatient.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getConsultation().getPatient().getNomComplet()));
        colMontant.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        String.format("%,.0f FCFA", d.getValue().getMontantTotal())));
        colMode.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getModePaiement() != null
                                ? d.getValue().getModePaiement().name() : "-"));
        colStatut.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getStatutPaiement().name()));

        // Couleur statut
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle(item.equals("PAYE")
                        ? "-fx-text-fill:#16A34A;-fx-font-weight:bold;"
                        : "-fx-text-fill:#DC2626;-fx-font-weight:bold;");
            }
        });

        // Actions
        colActions.setCellFactory(col -> new TableCell<>() {
            final Button btnPayer = new Button("✅ Payer");
            final Button btnPdf   = new Button("📄 PDF");
            final HBox   box      = new HBox(6, btnPayer, btnPdf);
            {
                btnPayer.setStyle("-fx-background-color:#DCFCE7;-fx-background-radius:6;-fx-cursor:hand;");
                btnPdf.setStyle("-fx-background-color:#DBEAFE;-fx-background-radius:6;-fx-cursor:hand;");
                btnPayer.setOnAction(e -> {
                    Facture f = getTableView().getItems().get(getIndex());
                    marquerPayee(f);
                });
                btnPdf.setOnAction(e -> {
                    Facture f = getTableView().getItems().get(getIndex());
                    Stage stage = (Stage) factureTable.getScene().getWindow();
                    PdfUtil.exporterFacture(f, stage);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                Facture f = getTableView().getItems().get(getIndex());
                btnPayer.setDisable(f.getStatutPaiement() == StatutPaiement.PAYE);
                setGraphic(box);
            }
        });
    }

    @FXML private void handleTous() { chargerTous(); }
    @FXML private void handleNonPayees() {
        factureTable.setItems(FXCollections.observableArrayList(
                factureService.getParStatut(StatutPaiement.NON_PAYE)));
    }

    @FXML
    private void handleAjouter() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/thierno/gestionclinique/views/facture_form.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Nouvelle Facture");

            FactureFormController ctrl = loader.getController();
            ctrl.setOnSaved(this::chargerTous);
            stage.showAndWait();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void chargerTous() {
        factureTable.setItems(FXCollections.observableArrayList(
                factureService.getHistorique()));
    }

    private void marquerPayee(Facture facture) {
        // Choix du mode de paiement
        ChoiceDialog<ModePaiement> dialog = new ChoiceDialog<>(
                ModePaiement.ESPECES, ModePaiement.values());
        dialog.setTitle("Mode de paiement");
        dialog.setHeaderText("Choisir le mode de paiement");
        Optional<ModePaiement> result = dialog.showAndWait();
        result.ifPresent(mode -> {
            factureService.marquerPayee(facture.getId(), mode);
            chargerTous();
        });
    }
}