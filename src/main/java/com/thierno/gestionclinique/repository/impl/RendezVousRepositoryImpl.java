package com.thierno.gestionclinique.repository.impl;

import com.thierno.gestionclinique.config.JpaConfig;
import com.thierno.gestionclinique.model.RendezVous;
import com.thierno.gestionclinique.repository.RendezVousRepository;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class RendezVousRepositoryImpl
        extends GenericRepositoryImpl<RendezVous>
        implements RendezVousRepository {

    public RendezVousRepositoryImpl() {
        super(RendezVous.class);
    }

    @Override
    public List<RendezVous> findByDate(LocalDate date) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM RendezVous r WHERE FUNCTION('DATE', r.dateHeure) = :date",
                            RendezVous.class)
                    .setParameter("date", date)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<RendezVous> findByMedecin(Long medecinId) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM RendezVous r WHERE r.medecin.id = :id",
                            RendezVous.class)
                    .setParameter("id", medecinId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<RendezVous> findByPatient(Long patientId) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM RendezVous r WHERE r.patient.id = :id",
                            RendezVous.class)
                    .setParameter("id", patientId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public boolean existsConflict(Long medecinId, LocalDateTime dateHeure) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            Long count = em.createQuery(
                            "SELECT COUNT(r) FROM RendezVous r " +
                                    "WHERE r.medecin.id = :medecinId " +
                                    "AND r.dateHeure = :dateHeure " +
                                    "AND r.statut = 'PROGRAMME'",
                            Long.class)
                    .setParameter("medecinId", medecinId)
                    .setParameter("dateHeure", dateHeure)
                    .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }
}