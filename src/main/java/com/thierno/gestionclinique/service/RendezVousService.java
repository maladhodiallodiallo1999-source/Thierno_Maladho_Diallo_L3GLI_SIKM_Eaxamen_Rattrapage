package com.thierno.gestionclinique.service;

import com.thierno.gestionclinique.model.RendezVous;

import java.util.List;

public interface RendezVousService {
    RendezVous planifier(RendezVous rendezVous);
    RendezVous modifier(RendezVous rendezVous);
    void annuler(Long id);
    List<RendezVous> getRendezVousDuJour();
    List<RendezVous> getParMedecin(Long medecinId);
    List<RendezVous> getParPatient(Long patientId);
    List<RendezVous> listerTous();
}