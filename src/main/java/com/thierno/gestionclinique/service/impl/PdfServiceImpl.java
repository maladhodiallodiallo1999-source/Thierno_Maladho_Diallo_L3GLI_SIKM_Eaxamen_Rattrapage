package com.thierno.gestionclinique.service.impl;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.thierno.gestionclinique.model.Consultation;
import com.thierno.gestionclinique.model.Facture;
import com.thierno.gestionclinique.service.PdfService;

import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;

public class PdfServiceImpl implements PdfService {

    // ===== Polices et couleurs =====
    private static final BaseColor BLEU        = new BaseColor(37, 99, 235);
    private static final BaseColor BLEU_CLAIR  = new BaseColor(219, 234, 254);
    private static final BaseColor GRIS_CLAIR  = new BaseColor(241, 245, 249);
    private static final BaseColor TEXTE_SOMBRE= new BaseColor(30, 41, 59);

    private static final Font FONT_TITRE      = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD, BaseColor.WHITE);
    private static final Font FONT_SOUS_TITRE = new Font(Font.FontFamily.HELVETICA, 13, Font.BOLD, BLEU);
    private static final Font FONT_LABEL      = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, TEXTE_SOMBRE);
    private static final Font FONT_VALEUR     = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, TEXTE_SOMBRE);
    private static final Font FONT_SMALL      = new Font(Font.FontFamily.HELVETICA, 9, Font.ITALIC, BaseColor.GRAY);

    private static final DateTimeFormatter FMT      = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FMT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // =====================================================
    //  ORDONNANCE MÉDICALE
    // =====================================================
    @Override
    public void genererOrdonnance(Consultation consultation, String cheminSortie) {
        try {
            Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(doc, new FileOutputStream(cheminSortie));
            doc.open();

            // --- En-tête ---
            ajouterEntete(doc, "ORDONNANCE MÉDICALE");

            // --- Infos clinique ---
            doc.add(infoClinique());
            doc.add(Chunk.NEWLINE);

            // --- Infos patient ---
            doc.add(sectionTitre("Informations du Patient"));
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            ajouterLigne(infoTable, "Nom complet :",  consultation.getPatient().getNomComplet());
            ajouterLigne(infoTable, "Date de naissance :",
                    consultation.getPatient().getDateNaissance().format(FMT_DATE));
            ajouterLigne(infoTable, "Téléphone :", consultation.getPatient().getTelephone());
            ajouterLigne(infoTable, "Groupe sanguin :",
                    consultation.getPatient().getGroupeSanguin() != null
                            ? consultation.getPatient().getGroupeSanguin().name() : "-");
            doc.add(infoTable);
            doc.add(Chunk.NEWLINE);

            // --- Consultation ---
            doc.add(sectionTitre("Consultation du " +
                    consultation.getDateConsultation().format(FMT)));
            PdfPTable consultTable = new PdfPTable(2);
            consultTable.setWidthPercentage(100);
            ajouterLigne(consultTable, "Médecin :", "Dr. " + consultation.getMedecin().getNomComplet());
            doc.add(consultTable);
            doc.add(Chunk.NEWLINE);

            // --- Diagnostic ---
            doc.add(sectionTitre("Diagnostic"));
            doc.add(blocTexte(consultation.getDiagnostic()));
            doc.add(Chunk.NEWLINE);

            // --- Observations ---
            if (consultation.getObservations() != null && !consultation.getObservations().isBlank()) {
                doc.add(sectionTitre("Observations"));
                doc.add(blocTexte(consultation.getObservations()));
                doc.add(Chunk.NEWLINE);
            }

            // --- Prescription ---
            if (consultation.getPrescription() != null && !consultation.getPrescription().isBlank()) {
                doc.add(sectionTitre("Prescription"));
                doc.add(blocTexte(consultation.getPrescription()));
                doc.add(Chunk.NEWLINE);
            }

            // --- Signature ---
            doc.add(Chunk.NEWLINE);
            doc.add(signature("Dr. " + consultation.getMedecin().getNomComplet()));

            // --- Pied de page ---
            doc.add(piedDePage());

            doc.close();

        } catch (Exception e) {
            throw new RuntimeException("Erreur génération ordonnance PDF : " + e.getMessage(), e);
        }
    }

    // =====================================================
    //  FACTURE
    // =====================================================
    @Override
    public void genererFacturePdf(Facture facture, String cheminSortie) {
        try {
            Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(doc, new FileOutputStream(cheminSortie));
            doc.open();

            // --- En-tête ---
            ajouterEntete(doc, "FACTURE");

            // --- Infos clinique ---
            doc.add(infoClinique());
            doc.add(Chunk.NEWLINE);

            // --- Numéro facture ---
            Paragraph numFact = new Paragraph("Facture N° : F-" + facture.getId(), FONT_SOUS_TITRE);
            numFact.setAlignment(Element.ALIGN_RIGHT);
            doc.add(numFact);
            doc.add(Chunk.NEWLINE);

            // --- Infos patient ---
            doc.add(sectionTitre("Patient"));
            PdfPTable patientTable = new PdfPTable(2);
            patientTable.setWidthPercentage(100);
            ajouterLigne(patientTable, "Nom complet :",
                    facture.getConsultation().getPatient().getNomComplet());
            ajouterLigne(patientTable, "Téléphone :",
                    facture.getConsultation().getPatient().getTelephone());
            ajouterLigne(patientTable, "Adresse :",
                    facture.getConsultation().getPatient().getAdresse());
            doc.add(patientTable);
            doc.add(Chunk.NEWLINE);

            // --- Détails prestation ---
            doc.add(sectionTitre("Détails de la Prestation"));
            PdfPTable detailTable = new PdfPTable(new float[]{3f, 1f});
            detailTable.setWidthPercentage(100);

            // En-tête tableau
            PdfPCell hDesc = celluleEnteteTab("Description");
            PdfPCell hMont = celluleEnteteTab("Montant");
            detailTable.addCell(hDesc);
            detailTable.addCell(hMont);

            // Ligne prestation
            detailTable.addCell(celluleTab("Consultation médicale du "
                    + facture.getConsultation().getDateConsultation().format(FMT_DATE)
                    + " — Dr. " + facture.getConsultation().getMedecin().getNomComplet()));
            detailTable.addCell(celluleTab(
                    String.format("%,.0f FCFA", facture.getMontantTotal())));

            doc.add(detailTable);
            doc.add(Chunk.NEWLINE);

            // --- Total ---
            PdfPTable totalTable = new PdfPTable(new float[]{3f, 1f});
            totalTable.setWidthPercentage(100);
            PdfPCell labelTotal = new PdfPCell(new Phrase("TOTAL", FONT_LABEL));
            labelTotal.setBackgroundColor(BLEU_CLAIR);
            labelTotal.setPadding(8);
            labelTotal.setBorder(Rectangle.NO_BORDER);
            PdfPCell valTotal = new PdfPCell(new Phrase(
                    String.format("%,.0f FCFA", facture.getMontantTotal()),
                    new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BLEU)));
            valTotal.setBackgroundColor(BLEU_CLAIR);
            valTotal.setPadding(8);
            valTotal.setBorder(Rectangle.NO_BORDER);
            valTotal.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.addCell(labelTotal);
            totalTable.addCell(valTotal);
            doc.add(totalTable);
            doc.add(Chunk.NEWLINE);

            // --- Paiement ---
            doc.add(sectionTitre("Informations de Paiement"));
            PdfPTable paiTable = new PdfPTable(2);
            paiTable.setWidthPercentage(100);
            ajouterLigne(paiTable, "Date de facturation :",
                    facture.getDateFacture().format(FMT));
            ajouterLigne(paiTable, "Mode de paiement :",
                    facture.getModePaiement() != null ? facture.getModePaiement().name() : "-");
            ajouterLigne(paiTable, "Statut :", facture.getStatutPaiement().name());
            doc.add(paiTable);

            // --- Pied de page ---
            doc.add(Chunk.NEWLINE);
            doc.add(piedDePage());

            doc.close();

        } catch (Exception e) {
            throw new RuntimeException("Erreur génération facture PDF : " + e.getMessage(), e);
        }
    }

    // =====================================================
    //  MÉTHODES UTILITAIRES
    // =====================================================

    private void ajouterEntete(Document doc, String titre) throws DocumentException {
        PdfPTable header = new PdfPTable(1);
        header.setWidthPercentage(100);
        PdfPCell cell = new PdfPCell(new Phrase("🏥  CLINIQUE MÉDICALE  —  " + titre, FONT_TITRE));
        cell.setBackgroundColor(BLEU);
        cell.setPadding(16);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        header.addCell(cell);
        doc.add(header);
        doc.add(Chunk.NEWLINE);
    }

    private Paragraph infoClinique() {
        Paragraph p = new Paragraph();
        p.add(new Chunk("Clinique Médicale Privée\n", FONT_LABEL));
        p.add(new Chunk("Adresse : Dakar, Sénégal  |  Tél : +221 33 000 00 00  |  Email : contact@clinique.sn\n", FONT_SMALL));
        p.setAlignment(Element.ALIGN_CENTER);
        return p;
    }

    private Paragraph sectionTitre(String texte) {
        Paragraph p = new Paragraph(texte, FONT_SOUS_TITRE);
        p.setSpacingBefore(8);
        p.setSpacingAfter(4);
        return p;
    }

    private Paragraph blocTexte(String texte) {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        PdfPCell cell = new PdfPCell(new Phrase(texte, FONT_VALEUR));
        cell.setBackgroundColor(GRIS_CLAIR);
        cell.setPadding(10);
        cell.setBorder(Rectangle.NO_BORDER);
        // Retourner un paragraphe avec la table dedans n'est pas possible directement
        // On utilise un paragraphe simple
        return new Paragraph(texte, FONT_VALEUR);
    }

    private void ajouterLigne(PdfPTable table, String label, String valeur) {
        PdfPCell cellLabel = new PdfPCell(new Phrase(label, FONT_LABEL));
        cellLabel.setBorder(Rectangle.BOTTOM);
        cellLabel.setBorderColor(BaseColor.LIGHT_GRAY);
        cellLabel.setPadding(6);
        cellLabel.setBackgroundColor(GRIS_CLAIR);

        PdfPCell cellValeur = new PdfPCell(new Phrase(valeur, FONT_VALEUR));
        cellValeur.setBorder(Rectangle.BOTTOM);
        cellValeur.setBorderColor(BaseColor.LIGHT_GRAY);
        cellValeur.setPadding(6);

        table.addCell(cellLabel);
        table.addCell(cellValeur);
    }

    private PdfPCell celluleEnteteTab(String texte) {
        PdfPCell cell = new PdfPCell(new Phrase(texte, FONT_LABEL));
        cell.setBackgroundColor(BLEU);
        cell.setPadding(8);
        cell.setBorder(Rectangle.NO_BORDER);
        // Changer la couleur du texte en blanc
        PdfPCell c2 = new PdfPCell(new Phrase(texte,
                new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE)));
        c2.setBackgroundColor(BLEU);
        c2.setPadding(8);
        c2.setBorder(Rectangle.NO_BORDER);
        return c2;
    }

    private PdfPCell celluleTab(String texte) {
        PdfPCell cell = new PdfPCell(new Phrase(texte, FONT_VALEUR));
        cell.setPadding(7);
        cell.setBorderColor(BaseColor.LIGHT_GRAY);
        return cell;
    }

    private Paragraph signature(String nomMedecin) {
        Paragraph p = new Paragraph();
        p.setAlignment(Element.ALIGN_RIGHT);
        p.add(new Chunk("Signature du médecin\n\n\n", FONT_LABEL));
        p.add(new Chunk("_____________________\n", FONT_VALEUR));
        p.add(new Chunk(nomMedecin, FONT_LABEL));
        return p;
    }

    private Paragraph piedDePage() {
        Paragraph p = new Paragraph(
                "Document généré automatiquement par le Système de Gestion de la Clinique Médicale",
                FONT_SMALL);
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingBefore(20);
        return p;
    }
}