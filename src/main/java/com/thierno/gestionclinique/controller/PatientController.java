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
import com.thierno.gestionclinique.model.Patient;
import com.thierno.gestionclinique.service.PatientService;
import com.thierno.gestionclinique.service.impl.PatientServiceImpl;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class PatientController implements Initializable {

    @FXML private TableView<Patient>           patientsTable;
    @FXML private TableColumn<Patient, String> colNom;
    @FXML private TableColumn<Patient, String> colPrenom;
    @FXML private TableColumn<Patient, String> colDDN;
    @FXML private TableColumn<Patient, String> colSexe;
    @FXML private TableColumn<Patient, String> colTel;
    @FXML private TableColumn<Patient, String> colSanguin;
    @FXML private TableColumn<Patient, Void>   colActions;
    @FXML private TextField                    searchField;

    private final PatientService patientService = new PatientServiceImpl();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();
        chargerPatients();
    }

    private void configurerColonnes() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colDDN.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getDateNaissance().format(fmt)
                )
        );
        colSexe.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getSexe().name()
                )
        );
        colTel.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colSanguin.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getGroupeSanguin() != null
                                ? data.getValue().getGroupeSanguin().name() : "-"
                )
        );

        // Colonne Actions avec boutons Modifier / Supprimer
        colActions.setCellFactory(col -> new TableCell<>() {
            final Button btnModifier  = new Button("✏️");
            final Button btnSupprimer = new Button("🗑️");
            final HBox   box          = new HBox(6, btnModifier, btnSupprimer);

            {
                btnModifier.setStyle("-fx-background-color:#DBEAFE;-fx-background-radius:6;-fx-cursor:hand;");
                btnSupprimer.setStyle("-fx-background-color:#FEE2E2;-fx-background-radius:6;-fx-cursor:hand;");

                btnModifier.setOnAction(e -> {
                    Patient p = getTableView().getItems().get(getIndex());
                    ouvrirFormulaire(p);
                });
                btnSupprimer.setOnAction(e -> {
                    Patient p = getTableView().getItems().get(getIndex());
                    confirmerSuppression(p);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void chargerPatients() {
        List<Patient> liste = patientService.listerPatients();
        patientsTable.setItems(FXCollections.observableArrayList(liste));
    }

    @FXML
    private void handleSearch() {
        String kw = searchField.getText().trim();
        List<Patient> liste = patientService.rechercherPatient(kw);
        patientsTable.setItems(FXCollections.observableArrayList(liste));
    }

    @FXML
    private void handleAjouter() {
        ouvrirFormulaire(null);
    }

    private void ouvrirFormulaire(Patient patient) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/thierno/gestionclinique/views/patient_form.fxml")
            );
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(patient == null ? "Nouveau Patient" : "Modifier Patient");

            PatientFormController ctrl = loader.getController();
            ctrl.setPatient(patient);
            ctrl.setOnSaved(this::chargerPatients);

            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void confirmerSuppression(Patient patient) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer le patient");
        alert.setContentText("Voulez-vous vraiment supprimer "
                + patient.getNomComplet() + " ?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            patientService.supprimerPatient(patient.getId());
            chargerPatients();
        }
    }
}