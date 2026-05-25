package com.thierno.gestionclinique.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import com.thierno.gestionclinique.model.Patient;
import com.thierno.gestionclinique.model.RendezVous;
import com.thierno.gestionclinique.model.Utilisateur;
import com.thierno.gestionclinique.model.enums.Role;
import com.thierno.gestionclinique.service.PatientService;
import com.thierno.gestionclinique.service.RendezVousService;
import com.thierno.gestionclinique.service.impl.PatientServiceImpl;
import com.thierno.gestionclinique.service.impl.RendezVousServiceImpl;
import com.thierno.gestionclinique.repository.UtilisateurRepository;
import com.thierno.gestionclinique.repository.impl.UtilisateurRepositoryImpl;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.ResourceBundle;

public class RendezVousFormController implements Initializable {

    @FXML private Label                 formTitle;
    @FXML private ComboBox<Patient>     patientCombo;
    @FXML private ComboBox<Utilisateur> medecinCombo;
    @FXML private DatePicker            datePicker;
    @FXML private ComboBox<String>      heureCombo;
    @FXML private TextField             motifField;
    @FXML private Label                 errorLabel;

    private RendezVous rdvEnEdition;
    private Runnable   onSaved;

    private final PatientService        patientService  = new PatientServiceImpl();
    private final RendezVousService     rdvService      = new RendezVousServiceImpl();
    private final UtilisateurRepository utilisateurRepo = new UtilisateurRepositoryImpl();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Charger les patients
        List<Patient> patients = patientService.listerPatients();
        patientCombo.getItems().setAll(patients);
        patientCombo.setConverter(new javafx.util.StringConverter<>() {
            public String toString(Patient p)   { return p == null ? "" : p.getNomComplet(); }
            public Patient fromString(String s) { return null; }
        });

        // Charger les médecins
        List<Utilisateur> medecins = utilisateurRepo.findByRole(Role.MEDECIN);
        medecinCombo.getItems().setAll(medecins);
        medecinCombo.setConverter(new javafx.util.StringConverter<>() {
            public String toString(Utilisateur u)   { return u == null ? "" : u.getNomComplet(); }
            public Utilisateur fromString(String s) { return null; }
        });

        // Créneaux horaires de 08:00 à 18:00 toutes les 30 minutes
        for (int h = 8; h <= 18; h++) {
            heureCombo.getItems().add(String.format("%02d:00", h));
            if (h < 18) heureCombo.getItems().add(String.format("%02d:30", h));
        }
    }

    public void setRendezVous(RendezVous rdv) {
        this.rdvEnEdition = rdv;
        if (rdv != null) {
            formTitle.setText("Modifier Rendez-vous");
            patientCombo.setValue(rdv.getPatient());
            medecinCombo.setValue(rdv.getMedecin());
            datePicker.setValue(rdv.getDateHeure().toLocalDate());
            heureCombo.setValue(rdv.getDateHeure().format(
                    java.time.format.DateTimeFormatter.ofPattern("HH:mm")));
            motifField.setText(rdv.getMotif());
        }
    }

    public void setOnSaved(Runnable onSaved) { this.onSaved = onSaved; }

    @FXML
    private void handleSauvegarder() {
        errorLabel.setText("");
        try {
            if (patientCombo.getValue() == null) throw new IllegalArgumentException("Sélectionnez un patient");
            if (medecinCombo.getValue() == null)  throw new IllegalArgumentException("Sélectionnez un médecin");
            if (datePicker.getValue() == null)    throw new IllegalArgumentException("Choisissez une date");
            if (heureCombo.getValue() == null)    throw new IllegalArgumentException("Choisissez une heure");

            String[] hm = heureCombo.getValue().split(":");
            LocalDateTime dateHeure = LocalDateTime.of(
                    datePicker.getValue(),
                    LocalTime.of(Integer.parseInt(hm[0]), Integer.parseInt(hm[1]))
            );

            RendezVous rdv = rdvEnEdition != null ? rdvEnEdition : new RendezVous();
            rdv.setPatient(patientCombo.getValue());
            rdv.setMedecin(medecinCombo.getValue());
            rdv.setDateHeure(dateHeure);
            rdv.setMotif(motifField.getText().trim());

            if (rdvEnEdition == null) {
                rdvService.planifier(rdv);
            } else {
                rdvService.modifier(rdv);
            }

            if (onSaved != null) onSaved.run();
            fermer();

        } catch (IllegalArgumentException | IllegalStateException e) {
            errorLabel.setText(e.getMessage());
        } catch (Exception e) {
            errorLabel.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML private void handleAnnuler() { fermer(); }

    private void fermer() {
        ((Stage) motifField.getScene().getWindow()).close();
    }
}