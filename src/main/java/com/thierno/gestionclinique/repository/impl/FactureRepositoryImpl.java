package com.thierno.gestionclinique.repository.impl;

import com.thierno.gestionclinique.config.JpaConfig;
import com.thierno.gestionclinique.model.Facture;
import com.thierno.gestionclinique.model.enums.StatutPaiement;
import com.thierno.gestionclinique.repository.FactureRepository;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class FactureRepositoryImpl
        extends GenericRepositoryImpl<Facture>
        implements FactureRepository {

    public FactureRepositoryImpl() {
        super(Facture.class);
    }

    @Override
    public List<Facture> findByStatut(StatutPaiement statut) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT f FROM Facture f WHERE f.statutPaiement = :statut",
                            Facture.class)
                    .setParameter("statut", statut)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Facture> findByConsultation(Long consultationId) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT f FROM Facture f WHERE f.consultation.id = :id",
                            Facture.class)
                    .setParameter("id", consultationId)
                    .getResultStream()
                    .findFirst();
        } finally {
            em.close();
        }
    }
}