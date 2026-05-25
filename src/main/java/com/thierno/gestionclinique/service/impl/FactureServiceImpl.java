package com.thierno.gestionclinique.service.impl;

import com.thierno.gestionclinique.model.Consultation;
import com.thierno.gestionclinique.model.Facture;
import com.thierno.gestionclinique.model.enums.ModePaiement;
import com.thierno.gestionclinique.model.enums.StatutPaiement;
import com.thierno.gestionclinique.repository.ConsultationRepository;
import com.thierno.gestionclinique.repository.FactureRepository;
import com.thierno.gestionclinique.repository.impl.ConsultationRepositoryImpl;
import com.thierno.gestionclinique.repository.impl.FactureRepositoryImpl;
import com.thierno.gestionclinique.service.FactureService;

import java.time.LocalDateTime;
import java.util.List;

public class FactureServiceImpl implements FactureService {

    private final FactureRepository      factureRepository;
    private final ConsultationRepository consultationRepository;

    public FactureServiceImpl() {
        this.factureRepository      = new FactureRepositoryImpl();
        this.consultationRepository = new ConsultationRepositoryImpl();
    }

    @Override
    public Facture genererFacture(Long consultationId, double montant, ModePaiement modePaiement) {
        if (consultationId == null) throw new IllegalArgumentException("ID consultation invalide");
        if (montant <= 0)           throw new IllegalArgumentException("Le montant doit être positif");

        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new RuntimeException("Consultation introuvable"));

        // Vérifier qu'une facture n'existe pas déjà pour cette consultation
        boolean existe = factureRepository.findByConsultation(consultationId).isPresent();
        if (existe) throw new IllegalStateException("Une facture existe déjà pour cette consultation");

        Facture facture = new Facture();
        facture.setDateFacture(LocalDateTime.now());
        facture.setMontantTotal(montant);
        facture.setStatutPaiement(StatutPaiement.NON_PAYE);
        facture.setModePaiement(modePaiement);
        facture.setConsultation(consultation);

        return factureRepository.save(facture);
    }

    @Override
    public Facture marquerPayee(Long factureId, ModePaiement modePaiement) {
        if (factureId == null) throw new IllegalArgumentException("ID facture invalide");

        Facture facture = factureRepository.findById(factureId)
                .orElseThrow(() -> new RuntimeException("Facture introuvable"));

        if (facture.getStatutPaiement() == StatutPaiement.PAYE) {
            throw new IllegalStateException("Cette facture est déjà payée");
        }

        facture.marquerPayee(modePaiement);
        return factureRepository.update(facture);
    }

    @Override
    public List<Facture> getHistorique() {
        return factureRepository.findAll();
    }

    @Override
    public List<Facture> getParStatut(StatutPaiement statut) {
        if (statut == null) throw new IllegalArgumentException("Statut invalide");
        return factureRepository.findByStatut(statut);
    }

    @Override
    public Facture findById(Long id) {
        return factureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Facture introuvable avec l'id : " + id));
    }
}