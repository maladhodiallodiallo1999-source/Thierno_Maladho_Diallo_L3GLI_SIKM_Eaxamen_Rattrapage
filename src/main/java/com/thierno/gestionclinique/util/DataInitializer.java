package com.thierno.gestionclinique.util;

import com.thierno.gestionclinique.model.enums.Role;
import com.thierno.gestionclinique.repository.UtilisateurRepository;
import com.thierno.gestionclinique.repository.impl.UtilisateurRepositoryImpl;
import com.thierno.gestionclinique.service.AuthService;
import com.thierno.gestionclinique.service.impl.AuthServiceImpl;

public class DataInitializer {


    private DataInitializer() {}

    public static void initialiser() {
        UtilisateurRepository repo = new UtilisateurRepositoryImpl();
        AuthService authService    = new AuthServiceImpl();

        if (repo.findAll().isEmpty()) {

            // ===== ADMIN =====
            authService.creerUtilisateur(
                    "Admin", "Super",
                    "admin@clinique.sn",
                    "admin123",
                    Role.ADMIN
            );



            System.out.println("Comptes créés avec succès !");
            System.out.println("========================================");
            System.out.println("ADMIN");
            System.out.println("  admin@clinique.sn / admin123");
            System.out.println("----------------------------------------");

        }
    }

}
