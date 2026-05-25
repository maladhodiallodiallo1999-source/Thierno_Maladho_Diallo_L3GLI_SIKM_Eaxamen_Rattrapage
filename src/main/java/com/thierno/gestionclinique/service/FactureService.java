package com.thierno.gestionclinique.service;

import com.thierno.gestionclinique.model.Facture;
import com.thierno.gestionclinique.model.enums.ModePaiement;
import com.thierno.gestionclinique.model.enums.StatutPaiement;

import java.util.List;

public interface FactureService {
    Facture genererFacture(Long consultationId, double montant, ModePaiement modePaiement);
    Facture marquerPayee(Long factureId, ModePaiement modePaiement);
    List<Facture> getHistorique();
    List<Facture> getParStatut(StatutPaiement statut);
    Facture findById(Long id);
}