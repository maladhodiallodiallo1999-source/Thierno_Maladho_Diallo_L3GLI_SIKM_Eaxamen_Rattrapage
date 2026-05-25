package com.thierno.gestionclinique.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import com.thierno.gestionclinique.model.RendezVous;
import com.thierno.gestionclinique.model.enums.StatutPaiement;
import com.thierno.gestionclinique.service.*;
import com.thierno.gestionclinique.service.impl.*;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class AccueilController implements Initializable {

    @FXML private Label nbPatients;
    @FXML private Label nbRdvJour;
    @FXML private Label nbConsultations;
    @FXML private Label nbFactures;

    @FXML private TableView<RendezVous>           rdvDuJourTable;
    @FXML private TableColumn<RendezVous, String> rdvHeureCol;
    @FXML private TableColumn<RendezVous, String> rdvPatientCol;
    @FXML private TableColumn<RendezVous, String> rdvMedecinCol;
    @FXML private TableColumn<RendezVous, String> rdvMotifCol;
    @FXML private TableColumn<RendezVous, String> rdvStatutCol;

    private final PatientService      patientService      = new PatientServiceImpl();
    private final RendezVousService   rendezVousService   = new RendezVousServiceImpl();
    private final ConsultationService consultationService = new ConsultationServiceImpl();
    private final FactureService      factureService      = new FactureServiceImpl();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        chargerStatistiques();
        configurerTableau();
        chargerRdvDuJour();
    }

    private void chargerStatistiques() {
        nbPatients.setText(String.valueOf(patientService.listerPatients().size()));
        nbRdvJour.setText(String.valueOf(rendezVousService.getRendezVousDuJour().size()));
        nbConsultations.setText(String.valueOf(consultationService.listerToutes().size()));
        nbFactures.setText(String.valueOf(
                factureService.getParStatut(StatutPaiement.NON_PAYE).size()
        ));
    }

    private void configurerTableau() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");

        rdvHeureCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getDateHeure().format(fmt)
                )
        );
        rdvPatientCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getPatient().getNomComplet()
                )
        );
        rdvMedecinCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getMedecin().getNomComplet()
                )
        );
        rdvMotifCol.setCellValueFactory(new PropertyValueFactory<>("motif"));
        rdvStatutCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getStatut().name()
                )
        );
    }

    private void chargerRdvDuJour() {
        List<RendezVous> liste = rendezVousService.getRendezVousDuJour();
        rdvDuJourTable.setItems(FXCollections.observableArrayList(liste));
    }
}