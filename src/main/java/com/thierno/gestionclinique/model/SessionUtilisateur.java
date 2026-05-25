package com.thierno.gestionclinique.model;

import com.thierno.gestionclinique.model.enums.Role;

public class SessionUtilisateur {

    private static Long    userId;
    private static String  nom;
    private static String  prenom;
    private static String  email;
    private static Role role;

    // Constructeur privé → on ne peut pas instancier cette classe
    private SessionUtilisateur() {}

    /** Ouvre la session avec l'utilisateur connecté */
    public static void ouvrir(Utilisateur utilisateur) {
        userId = utilisateur.getId();
        nom    = utilisateur.getNom();
        prenom = utilisateur.getPrenom();
        email  = utilisateur.getEmail();
        role   = utilisateur.getRole();
    }

    /** Ferme la session (déconnexion) */
    public static void fermer() {
        userId = null;
        nom    = null;
        prenom = null;
        email  = null;
        role   = null;
    }

    /** Vérifie si un utilisateur est connecté */
    public static boolean isConnecte() {
        return userId != null;
    }

    // ===== Getters statiques =====

    public static Long getUserId() {
        return userId;
    }

    public static String getNom() {
        return nom;
    }

    public static String getPrenom() {
        return prenom;
    }

    public static String getEmail() {
        return email;
    }

    public static Role getRole() {
        return role;
    }

    public static String getNomComplet() {
        return prenom + " " + nom;
    }

    /** Vérifie si l'utilisateur connecté a un rôle donné */
    public static boolean hasRole(Role roleAttendu) {
        return role != null && role == roleAttendu;
    }
}

