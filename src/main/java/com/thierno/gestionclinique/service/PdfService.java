package com.thierno.gestionclinique.service;

import com.thierno.gestionclinique.model.Consultation;
import com.thierno.gestionclinique.model.Facture;

public interface PdfService {
    void genererOrdonnance(Consultation consultation, String cheminSortie);
    void genererFacturePdf(Facture facture, String cheminSortie);
}