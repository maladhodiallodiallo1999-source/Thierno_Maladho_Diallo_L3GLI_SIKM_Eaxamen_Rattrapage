package com.thierno.gestionclinique.repository;

import com.thierno.gestionclinique.model.Facture;
import com.thierno.gestionclinique.model.enums.StatutPaiement;

import java.util.List;
import java.util.Optional;

public interface FactureRepository extends GenericRepository<Facture> {
    List<Facture> findByStatut(StatutPaiement statut);
    Optional<Facture> findByConsultation(Long consultationId);
}