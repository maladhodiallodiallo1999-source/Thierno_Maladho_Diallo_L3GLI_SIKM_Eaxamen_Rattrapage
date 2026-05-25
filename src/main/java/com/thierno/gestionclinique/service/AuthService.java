package com.thierno.gestionclinique.service;

import com.thierno.gestionclinique.model.Utilisateur;
import com.thierno.gestionclinique.model.enums.Role;

public interface AuthService {
    boolean connecter(String email, String motDePasse);
    void deconnecter();
    boolean hasRole(Role role);
    Utilisateur creerUtilisateur(String nom, String prenom, String email,
                                 String motDePasse, Role role);
}