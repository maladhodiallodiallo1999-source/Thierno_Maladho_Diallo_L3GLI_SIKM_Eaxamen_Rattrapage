package com.thierno.gestionclinique.util;

import javafx.stage.FileChooser;
import javafx.stage.Stage;
import com.thierno.gestionclinique.model.Consultation;
import com.thierno.gestionclinique.model.Facture;
import com.thierno.gestionclinique.service.PdfService;
import com.thierno.gestionclinique.service.impl.PdfServiceImpl;

import java.io.File;

/**
 * Utilitaire pour déclencher la génération PDF depuis n'importe quel controller.
 */
public class PdfUtil {

    private static final PdfService pdfService = new PdfServiceImpl();

    private PdfUtil() {}

    /** Ouvre un FileChooser et génère l'ordonnance PDF */
    public static void exporterOrdonnance(Consultation consultation, Stage stage) {
        File fichier = choisirFichier(stage,
                "Ordonnance_" + consultation.getPatient().getNom() + ".pdf");
        if (fichier != null) {
            try {
                pdfService.genererOrdonnance(consultation, fichier.getAbsolutePath());
                afficherSucces("Ordonnance générée :\n" + fichier.getAbsolutePath());
            } catch (Exception e) {
                afficherErreur("Erreur : " + e.getMessage());
            }
        }
    }

    /** Ouvre un FileChooser et génère la facture PDF */
    public static void exporterFacture(Facture facture, Stage stage) {
        File fichier = choisirFichier(stage,
                "Facture_" + facture.getId() + ".pdf");
        if (fichier != null) {
            try {
                pdfService.genererFacturePdf(facture, fichier.getAbsolutePath());
                afficherSucces("Facture générée :\n" + fichier.getAbsolutePath());
            } catch (Exception e) {
                afficherErreur("Erreur : " + e.getMessage());
            }
        }
    }

    private static File choisirFichier(Stage stage, String nomDefaut) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Enregistrer le PDF");
        chooser.setInitialFileName(nomDefaut);
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        return chooser.showSaveDialog(stage);
    }

    private static void afficherSucces(String message) {
        javafx.scene.control.Alert alert =
                new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText("PDF généré avec succès ");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static void afficherErreur(String message) {
        javafx.scene.control.Alert alert =
                new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText("Échec de la génération PDF");
        alert.setContentText(message);
        alert.showAndWait();
    }
}