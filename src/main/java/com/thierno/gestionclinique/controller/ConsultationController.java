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
import com.thierno.gestionclinique.model.Consultation;
import com.thierno.gestionclinique.service.ConsultationService;
import com.thierno.gestionclinique.service.impl.ConsultationServiceImpl;
import com.thierno.gestionclinique.util.PdfUtil;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class ConsultationController implements Initializable {

    @FXML private TableView<Consultation>           consultTable;
    @FXML private TableColumn<Consultation, String> colDate;
    @FXML private TableColumn<Consultation, String> colPatient;
    @FXML private TableColumn<Consultation, String> colMedecin;
    @FXML private TableColumn<Consultation, String> colDiagnostic;
    @FXML private TableColumn<Consultation, String> colPrescription;
    @FXML private TableColumn<Consultation, Void>   colActions;

    private final ConsultationService consultService = new ConsultationServiceImpl();
    private final DateTimeFormatter   fmt            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();
        chargerConsultations();
    }

    private void configurerColonnes() {
        colDate.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getDateConsultation().format(fmt)));
        colPatient.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getPatient().getNomComplet()));
        colMedecin.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getMedecin().getNomComplet()));
        colDiagnostic.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("diagnostic"));
        colPrescription.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("prescription"));

        colActions.setCellFactory(col -> new TableCell<>() {
            final Button btnVoir       = new Button("👁️");
            final Button btnOrdonnance = new Button("📄 PDF");
            final HBox   box           = new HBox(6, btnVoir, btnOrdonnance);
            {
                btnVoir.setStyle("-fx-background-color:#DBEAFE;-fx-background-radius:6;-fx-cursor:hand;");
                btnOrdonnance.setStyle("-fx-background-color:#DCFCE7;-fx-background-radius:6;-fx-cursor:hand;");
                btnVoir.setOnAction(e -> {
                    Consultation c = getTableView().getItems().get(getIndex());
                    ouvrirDetails(c);
                });
                btnOrdonnance.setOnAction(e -> {
                    Consultation c = getTableView().getItems().get(getIndex());
                    Stage stage = (Stage) consultTable.getScene().getWindow();
                    PdfUtil.exporterOrdonnance(c, stage);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void chargerConsultations() {
        consultTable.setItems(FXCollections.observableArrayList(
                consultService.listerToutes()));
    }

    @FXML
    private void handleAjouter() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/thierno/gestionclinique/views/consultation_form.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Nouvelle Consultation");

            ConsultationFormController ctrl = loader.getController();
            ctrl.setOnSaved(this::chargerConsultations);
            stage.showAndWait();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void ouvrirDetails(Consultation c) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Détails consultation");
        alert.setHeaderText("Patient : " + c.getPatient().getNomComplet());
        alert.setContentText(
                "Date       : " + c.getDateConsultation().format(fmt) + "\n" +
                        "Médecin    : " + c.getMedecin().getNomComplet() + "\n\n" +
                        "Diagnostic : " + c.getDiagnostic() + "\n\n" +
                        "Observations : " + (c.getObservations() != null ? c.getObservations() : "-") + "\n\n" +
                        "Prescription : " + (c.getPrescription() != null ? c.getPrescription() : "-")
        );
        alert.showAndWait();
    }
}