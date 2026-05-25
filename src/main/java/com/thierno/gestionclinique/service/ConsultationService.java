package com.thierno.gestionclinique.service;

import com.thierno.gestionclinique.model.Consultation;

import java.util.List;

public interface ConsultationService {
    Consultation enregistrer(Consultation consultation);
    Consultation modifier(Consultation consultation);
    List<Consultation> getParPatient(Long patientId);
    List<Consultation> getParMedecin(Long medecinId);
    Consultation findById(Long id);
    List<Consultation> listerToutes();
}