package com.thierno.gestionclinique.service.impl;

import org.mindrot.jbcrypt.BCrypt;
import com.thierno.gestionclinique.model.SessionUtilisateur;
import com.thierno.gestionclinique.model.Utilisateur;
import com.thierno.gestionclinique.model.enums.Role;
import com.thierno.gestionclinique.repository.UtilisateurRepository;
import com.thierno.gestionclinique.repository.impl.UtilisateurRepositoryImpl;
import com.thierno.gestionclinique.service.AuthService;

import java.util.Optional;

public class AuthServiceImpl implements AuthService {

    private final UtilisateurRepository utilisateurRepository;

    public AuthServiceImpl() {
        this.utilisateurRepository = new UtilisateurRepositoryImpl();
    }


    @Override
    public boolean connecter(String email, String motDePasse) {
        if (email == null || email.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            return false;
        }

        Optional<Utilisateur> optUtilisateur = utilisateurRepository.findByEmail(email.trim());

        if (optUtilisateur.isEmpty()) {
            return false;
        }

        Utilisateur utilisateur = optUtilisateur.get();

        // Vérifier que le compte est actif
        if (!utilisateur.isActif()) {
            return false;
        }

        // Vérifier le mot de passe avec BCrypt
        if (!BCrypt.checkpw(motDePasse, utilisateur.getMotDePasseHash())) {
            return false;
        }

        // Ouvrir la session
        SessionUtilisateur.ouvrir(utilisateur);
        return true;
    }

    @Override
    public void deconnecter() {
        SessionUtilisateur.fermer();
    }

    @Override
    public boolean hasRole(Role role) {
        return SessionUtilisateur.hasRole(role);
    }

    @Override
    public Utilisateur creerUtilisateur(String nom, String prenom, String email,
                                        String motDePasse, Role role) {
        if (nom == null || nom.isBlank())      throw new IllegalArgumentException("Le nom est obligatoire");
        if (prenom == null || prenom.isBlank()) throw new IllegalArgumentException("Le prénom est obligatoire");
        if (email == null || email.isBlank())   throw new IllegalArgumentException("L'email est obligatoire");
        if (motDePasse == null || motDePasse.isBlank()) throw new IllegalArgumentException("Le mot de passe est obligatoire");

        // Hasher le mot de passe avant de le stocker
        String hash = BCrypt.hashpw(motDePasse, BCrypt.gensalt());

        Utilisateur utilisateur = new Utilisateur(nom, prenom, email, hash, role);
        return utilisateurRepository.save(utilisateur);
    }
}