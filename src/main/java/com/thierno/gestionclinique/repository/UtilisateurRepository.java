package com.thierno.gestionclinique.repository;

import com.thierno.gestionclinique.model.Utilisateur;
import com.thierno.gestionclinique.model.enums.Role;

import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository extends GenericRepository<Utilisateur> {
    Optional<Utilisateur> findByEmail(String email);
    List<Utilisateur> findByRole(Role role);
}