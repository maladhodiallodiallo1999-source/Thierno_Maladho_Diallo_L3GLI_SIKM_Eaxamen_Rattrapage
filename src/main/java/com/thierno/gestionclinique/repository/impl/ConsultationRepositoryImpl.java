package com.thierno.gestionclinique.repository.impl;

import com.thierno.gestionclinique.config.JpaConfig;
import com.thierno.gestionclinique.model.Consultation;
import com.thierno.gestionclinique.repository.ConsultationRepository;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class ConsultationRepositoryImpl
        extends GenericRepositoryImpl<Consultation>
        implements ConsultationRepository {

    public ConsultationRepositoryImpl() {
        super(Consultation.class);
    }

    @Override
    public List<Consultation> findByPatient(Long patientId) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT c FROM Consultation c WHERE c.patient.id = :id",
                            Consultation.class)
                    .setParameter("id", patientId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Consultation> findByMedecin(Long medecinId) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT c FROM Consultation c WHERE c.medecin.id = :id",
                            Consultation.class)
                    .setParameter("id", medecinId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Consultation> findByRendezVous(Long rendezVousId) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT c FROM Consultation c WHERE c.rendezVous.id = :id",
                            Consultation.class)
                    .setParameter("id", rendezVousId)
                    .getResultStream()
                    .findFirst();
        } finally {
            em.close();
        }
    }
}