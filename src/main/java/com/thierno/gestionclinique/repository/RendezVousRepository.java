package com.thierno.gestionclinique.repository;

import com.thierno.gestionclinique.model.RendezVous;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface RendezVousRepository extends GenericRepository<RendezVous> {
    List<RendezVous> findByDate(LocalDate date);
    List<RendezVous> findByMedecin(Long medecinId);
    List<RendezVous> findByPatient(Long patientId);
    // Vérifie si un médecin a déjà un RDV à ce créneau (contrainte métier)
    boolean existsConflict(Long medecinId, LocalDateTime dateHeure);
}