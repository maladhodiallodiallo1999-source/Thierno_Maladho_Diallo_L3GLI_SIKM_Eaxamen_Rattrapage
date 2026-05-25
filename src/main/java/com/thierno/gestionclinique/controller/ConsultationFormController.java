package com.thierno.gestionclinique.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import com.thierno.gestionclinique.model.Consultation;
import com.thierno.gestionclinique.model.RendezVous;
import com.thierno.gestionclinique.model.enums.StatutRendezVous;
import com.thierno.gestionclinique.service.ConsultationService;
import com.thierno.gestionclinique.service.RendezVousService;
import com.thierno.gestionclinique.service.impl.ConsultationServiceImpl;
import com.thierno.gestionclinique.service.impl.RendezVousServiceImpl;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class ConsultationFormController implements Initializable {

    @FXML private ComboBox<RendezVous> rdvCombo;
    @FXML private TextArea             diagnosticArea;
    @FXML private TextArea             observationsArea;
    @FXML private TextArea             prescriptionArea;
    @FXML private Label                errorLabel;

    private Runnable onSaved;
    private final ConsultationService consultService = new ConsultationServiceImpl();
    private final RendezVousService   rdvService     = new RendezVousServiceImpl();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Charger uniquement les RDV programmés (pas encore consultés)
        List<RendezVous> rdvProgrammes = rdvService.listerTous().stream()
                .filter(r -> r.getStatut() == StatutRendezVous.PROGRAMME)
                .collect(Collectors.toList());

        rdvCombo.getItems().setAll(rdvProgrammes);
        rdvCombo.setConverter(new javafx.util.StringConverter<>() {
            public String toString(RendezVous r) {
                if (r == null) return "";
                return r.getPatient().getNomComplet() + " — "
                        + r.getDateHeure().format(
                        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            }
            public RendezVous fromString(String s) { return null; }
        });
    }

    public void setOnSaved(Runnable onSaved) { this.onSaved = onSaved; }

    @FXML
    private void handleSauvegarder() {
        errorLabel.setText("");
        try {
            if (rdvCombo.getValue() == null)
                throw new IllegalArgumentException("Sélectionnez un rendez-vous");

            RendezVous rdv = rdvCombo.getValue();

            Consultation c = new Consultation();
            c.setPatient(rdv.getPatient());
            c.setMedecin(rdv.getMedecin());
            c.setRendezVous(rdv);
            c.setDiagnostic(diagnosticArea.getText().trim());
            c.setObservations(observationsArea.getText().trim());
            c.setPrescription(prescriptionArea.getText().trim());

            consultService.enregistrer(c);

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
        ((Stage) diagnosticArea.getScene().getWindow()).close();
    }
}