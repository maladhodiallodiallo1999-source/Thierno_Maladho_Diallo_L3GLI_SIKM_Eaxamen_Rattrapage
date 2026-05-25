package com.thierno.gestionclinique.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import com.thierno.gestionclinique.model.Consultation;
import com.thierno.gestionclinique.model.enums.ModePaiement;
import com.thierno.gestionclinique.service.ConsultationService;
import com.thierno.gestionclinique.service.FactureService;
import com.thierno.gestionclinique.service.impl.ConsultationServiceImpl;
import com.thierno.gestionclinique.service.impl.FactureServiceImpl;

import java.net.URL;
import java.util.ResourceBundle;

public class FactureFormController implements Initializable {

    @FXML private ComboBox<Consultation> consultCombo;
    @FXML private TextField              montantField;
    @FXML private ComboBox<ModePaiement> modeCombo;
    @FXML private Label                  errorLabel;

    private Runnable onSaved;
    private final FactureService      factureService = new FactureServiceImpl();
    private final ConsultationService consultService = new ConsultationServiceImpl();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        consultCombo.getItems().setAll(consultService.listerToutes());
        consultCombo.setConverter(new javafx.util.StringConverter<>() {
            public String toString(Consultation c) {
                if (c == null) return "";
                return c.getPatient().getNomComplet() + " — "
                        + c.getDateConsultation().format(
                        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            }
            public Consultation fromString(String s) { return null; }
        });
        modeCombo.getItems().setAll(ModePaiement.values());
        modeCombo.setValue(ModePaiement.ESPECES);
    }

    public void setOnSaved(Runnable onSaved) { this.onSaved = onSaved; }

    @FXML
    private void handleSauvegarder() {
        errorLabel.setText("");
        try {
            if (consultCombo.getValue() == null)
                throw new IllegalArgumentException("Sélectionnez une consultation");

            double montant = Double.parseDouble(montantField.getText().trim());

            factureService.genererFacture(
                    consultCombo.getValue().getId(),
                    montant,
                    modeCombo.getValue()
            );

            if (onSaved != null) onSaved.run();
            fermer();

        } catch (NumberFormatException e) {
            errorLabel.setText("Le montant doit être un nombre valide");
        } catch (IllegalArgumentException | IllegalStateException e) {
            errorLabel.setText(e.getMessage());
        } catch (Exception e) {
            errorLabel.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML private void handleAnnuler() { fermer(); }

    private void fermer() {
        ((Stage) montantField.getScene().getWindow()).close();
    }
}