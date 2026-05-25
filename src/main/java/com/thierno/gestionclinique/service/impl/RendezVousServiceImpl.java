package com.thierno.gestionclinique.service.impl;

import com.thierno.gestionclinique.model.RendezVous;
import com.thierno.gestionclinique.model.enums.StatutRendezVous;
import com.thierno.gestionclinique.repository.RendezVousRepository;
import com.thierno.gestionclinique.repository.impl.RendezVousRepositoryImpl;
import com.thierno.gestionclinique.service.RendezVousService;

import java.time.LocalDate;
import java.util.List;

public class RendezVousServiceImpl implements RendezVousService {

    private final RendezVousRepository rendezVousRepository;

    public RendezVousServiceImpl() {
        this.rendezVousRepository = new RendezVousRepositoryImpl();
    }

    @Override
    public RendezVous planifier(RendezVous rendezVous) {
        valider(rendezVous);

        // Contrainte métier : un médecin ne peut pas avoir 2 RDV au même horaire
        boolean conflit = rendezVousRepository.existsConflict(
                rendezVous.getMedecin().getId(),
                rendezVous.getDateHeure()
        );
        if (conflit) {
            throw new IllegalStateException(
                    "Ce médecin a déjà un rendez-vous à ce créneau horaire."
            );
        }

        rendezVous.setStatut(StatutRendezVous.PROGRAMME);
        return rendezVousRepository.save(rendezVous);
    }

    @Override
    public RendezVous modifier(RendezVous rendezVous) {
        valider(rendezVous);
        if (rendezVous.getId() == null) throw new IllegalArgumentException("ID rendez-vous manquant");

        // Vérifier le conflit en excluant le RDV actuel
        boolean conflit = rendezVousRepository.existsConflict(
                rendezVous.getMedecin().getId(),
                rendezVous.getDateHeure()
        );
        if (conflit) {
            throw new IllegalStateException(
                    "Ce médecin a déjà un rendez-vous à ce créneau horaire."
            );
        }

        return rendezVousRepository.update(rendezVous);
    }

    @Override
    public void annuler(Long id) {
        if (id == null) throw new IllegalArgumentException("ID invalide");

        RendezVous rdv = rendezVousRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rendez-vous introuvable"));

        rdv.annuler();
        rendezVousRepository.update(rdv);
    }

    @Override
    public List<RendezVous> getRendezVousDuJour() {
        return rendezVousRepository.findByDate(LocalDate.now());
    }

    @Override
    public List<RendezVous> getParMedecin(Long medecinId) {
        if (medecinId == null) throw new IllegalArgumentException("ID médecin invalide");
        return rendezVousRepository.findByMedecin(medecinId);
    }

    @Override
    public List<RendezVous> getParPatient(Long patientId) {
        if (patientId == null) throw new IllegalArgumentException("ID patient invalide");
        return rendezVousRepository.findByPatient(patientId);
    }

    @Override
    public List<RendezVous> listerTous() {
        return rendezVousRepository.findAll();
    }

    // ===== Validation =====
    private void valider(RendezVous r) {
        if (r == null)                   throw new IllegalArgumentException("Rendez-vous invalide");
        if (r.getPatient() == null)      throw new IllegalArgumentException("Le patient est obligatoire");
        if (r.getMedecin() == null)      throw new IllegalArgumentException("Le médecin est obligatoire");
        if (r.getDateHeure() == null)    throw new IllegalArgumentException("La date/heure est obligatoire");
        if (r.getMotif() == null || r.getMotif().isBlank()) throw new IllegalArgumentException("Le motif est obligatoire");
    }
}