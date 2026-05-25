module com.thierno.gestionclinique {

    // JavaFX
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    // Hibernate / JPA
    requires jakarta.persistence;
    requires org.hibernate.orm.core;

    // ✅ Requis par Hibernate
    requires java.naming;
    requires jakarta.transaction;
    requires jakarta.cdi;

    // BCrypt
    requires jbcrypt;

    // iText PDF
    requires itextpdf;

    // Lombok
    requires static lombok;

    // Logging
    requires java.sql;
    requires kotlin.stdlib;

    // ===== OPENS pour JavaFX (controllers FXML) =====
    opens com.thierno.gestionclinique to javafx.fxml, javafx.graphics;
    opens com.thierno.gestionclinique.controller to javafx.fxml;

    // ===== OPENS pour Hibernate (accès aux champs privés) =====
    opens com.thierno.gestionclinique.model to org.hibernate.orm.core, javafx.base;
    opens com.thierno.gestionclinique.model.enums to org.hibernate.orm.core;
    opens com.thierno.gestionclinique.config to org.hibernate.orm.core;

    // ===== EXPORTS =====
    exports com.thierno.gestionclinique;
    exports com.thierno.gestionclinique.controller;
    exports com.thierno.gestionclinique.model;
    exports com.thierno.gestionclinique.model.enums;
    exports com.thierno.gestionclinique.service;
    exports com.thierno.gestionclinique.service.impl;
    exports com.thierno.gestionclinique.repository;
    exports com.thierno.gestionclinique.repository.impl;
    exports com.thierno.gestionclinique.config;
}