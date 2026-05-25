package com.thierno.gestionclinique.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import com.thierno.gestionclinique.model.Patient;
import com.thierno.gestionclinique.model.enums.GroupeSanguin;
import com.thierno.gestionclinique.model.enums.Sexe;
import com.thierno.gestionclinique.service.PatientService;
import com.thierno.gestionclinique.service.impl.PatientServiceImpl;

import java.net.URL;
import java.util.ResourceBundle;

public class PatientFormController implements Initializable {

    @FXML private Label                   formTitle;
    @FXML private TextField               nomField;
    @FXML private TextField               prenomField;
    @FXML private DatePicker              dateNaissancePicker;
    @FXML private ComboBox<Sexe>          sexeCombo;
    @FXML private TextField               telephoneField;
    @FXML private TextField               adresseField;
    @FXML private ComboBox<GroupeSanguin> groupeSanguinCombo;
    @FXML private TextArea                antecedentsArea;
    @FXML private Label                   errorLabel;

    private Patient              patientEnEdition;
    private Runnable             onSaved;
    private final PatientService patientService = new PatientServiceImpl();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        sexeCombo.getItems().setAll(Sexe.values());
        groupeSanguinCombo.getItems().setAll(GroupeSanguin.values());
    }

    /** Appelé depuis PatientController pour pré-remplir en mode édition */
    public void setPatient(Patient patient) {
        this.patientEnEdition = patient;
        if (patient != null) {
            formTitle.setText("Modifier Patient");
            nomField.setText(patient.getNom());
            prenomField.setText(patient.getPrenom());
            dateNaissancePicker.setValue(patient.getDateNaissance());
            sexeCombo.setValue(patient.getSexe());
            telephoneField.setText(patient.getTelephone());
            adresseField.setText(patient.getAdresse());
            groupeSanguinCombo.setValue(patient.getGroupeSanguin());
            antecedentsArea.setText(patient.getAntecedentsMedicaux());
        }
    }

    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }

    @FXML
    private void handleSauvegarder() {
        errorLabel.setText("");
        try {
            Patient patient = patientEnEdition != null ? patientEnEdition : new Patient();
            patient.setNom(nomField.getText().trim());
            patient.setPrenom(prenomField.getText().trim());
            patient.setDateNaissance(dateNaissancePicker.getValue());
            patient.setSexe(sexeCombo.getValue());
            patient.setTelephone(telephoneField.getText().trim());
            patient.setAdresse(adresseField.getText().trim());
            patient.setGroupeSanguin(groupeSanguinCombo.getValue());
            patient.setAntecedentsMedicaux(antecedentsArea.getText());

            if (patientEnEdition == null) {
                patientService.ajouterPatient(patient);
            } else {
                patientService.modifierPatient(patient);
            }

            if (onSaved != null) onSaved.run();
            fermer();

        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
        } catch (Exception e) {
            errorLabel.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void handleAnnuler() {
        fermer();
    }

    private void fermer() {
        ((Stage) nomField.getScene().getWindow()).close();
    }
}