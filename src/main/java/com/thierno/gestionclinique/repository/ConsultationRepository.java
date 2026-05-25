package com.thierno.gestionclinique.repository;

import com.thierno.gestionclinique.model.Consultation;

import java.util.List;
import java.util.Optional;

public interface ConsultationRepository extends GenericRepository<Consultation> {
    List<Consultation> findByPatient(Long patientId);
    List<Consultation> findByMedecin(Long medecinId);
    Optional<Consultation> findByRendezVous(Long rendezVousId);
}