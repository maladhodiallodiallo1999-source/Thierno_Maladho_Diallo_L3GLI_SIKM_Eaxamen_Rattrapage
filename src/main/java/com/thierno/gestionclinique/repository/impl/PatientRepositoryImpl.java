package com.thierno.gestionclinique.repository.impl;

import com.thierno.gestionclinique.config.JpaConfig;
import com.thierno.gestionclinique.model.Patient;
import com.thierno.gestionclinique.repository.PatientRepository;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class PatientRepositoryImpl
        extends GenericRepositoryImpl<Patient>
        implements PatientRepository {

    public PatientRepositoryImpl() {
        super(Patient.class);
    }

    @Override
    public List<Patient> findByNomOrPrenom(String keyword) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            String kw = "%" + keyword.toLowerCase() + "%";
            return em.createQuery(
                            "SELECT p FROM Patient p WHERE LOWER(p.nom) LIKE :kw OR LOWER(p.prenom) LIKE :kw",
                            Patient.class)
                    .setParameter("kw", kw)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Patient> findByTelephone(String telephone) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT p FROM Patient p WHERE p.telephone = :tel", Patient.class)
                    .setParameter("tel", telephone)
                    .getResultStream()
                    .findFirst();
        } finally {
            em.close();
        }
    }
}