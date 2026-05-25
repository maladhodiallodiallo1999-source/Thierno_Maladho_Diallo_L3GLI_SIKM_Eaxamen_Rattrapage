package com.thierno.gestionclinique.repository.impl;

import com.thierno.gestionclinique.config.JpaConfig;
import com.thierno.gestionclinique.model.Utilisateur;
import com.thierno.gestionclinique.model.enums.Role;
import com.thierno.gestionclinique.repository.UtilisateurRepository;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class UtilisateurRepositoryImpl
        extends GenericRepositoryImpl<Utilisateur>
        implements UtilisateurRepository {

    public UtilisateurRepositoryImpl() {
        super(Utilisateur.class);
    }

    @Override
    public Optional<Utilisateur> findByEmail(String email) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT u FROM Utilisateur u WHERE u.email = :email", Utilisateur.class)
                    .setParameter("email", email)
                    .getResultStream()
                    .findFirst();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Utilisateur> findByRole(Role role) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT u FROM Utilisateur u WHERE u.role = :role", Utilisateur.class)
                    .setParameter("role", role)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}