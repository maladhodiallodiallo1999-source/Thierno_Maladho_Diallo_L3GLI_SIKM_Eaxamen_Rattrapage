package com.thierno.gestionclinique.service.impl;

import com.thierno.gestionclinique.model.Consultation;
import com.thierno.gestionclinique.model.RendezVous;
import com.thierno.gestionclinique.model.enums.StatutRendezVous;
import com.thierno.gestionclinique.repository.ConsultationRepository;
import com.thierno.gestionclinique.repository.RendezVousRepository;
import com.thierno.gestionclinique.repository.impl.ConsultationRepositoryImpl;
import com.thierno.gestionclinique.repository.impl.RendezVousRepositoryImpl;
import com.thierno.gestionclinique.service.ConsultationService;

import java.time.LocalDateTime;
import java.util.List;

public class ConsultationServiceImpl implements ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final RendezVousRepository   rendezVousRepository;

    public ConsultationServiceImpl() {
        this.consultationRepository = new ConsultationRepositoryImpl();
        this.rendezVousRepository   = new RendezVousRepositoryImpl();
    }

    @Override
    public Consultation enregistrer(Consultation consultation) {
        valider(consultation);

        // Marquer automatiquement le rendez-vous comme TERMINÉ
        RendezVous rdv = consultation.getRendezVous();
        rdv.terminer();
        rendezVousRepository.update(rdv);

        consultation.setDateConsultation(LocalDateTime.now());
        return consultationRepository.save(consultation);
    }

    @Override
    public Consultation modifier(Consultation consultation) {
        valider(consultation);
        if (consultation.getId() == null) throw new IllegalArgumentException("ID consultation manquant");
        return consultationRepository.update(consultation);
    }

    @Override
    public List<Consultation> getParPatient(Long patientId) {
        if (patientId == null) throw new IllegalArgumentException("ID patient invalide");
        return consultationRepository.findByPatient(patientId);
    }

    @Override
    public List<Consultation> getParMedecin(Long medecinId) {
        if (medecinId == null) throw new IllegalArgumentException("ID médecin invalide");
        return consultationRepository.findByMedecin(medecinId);
    }

    @Override
    public Consultation findById(Long id) {
        return consultationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Consultation introuvable avec l'id : " + id));
    }

    @Override
    public List<Consultation> listerToutes() {
        return consultationRepository.findAll();
    }


    private void valider(Consultation c) {
        if (c == null)                    throw new IllegalArgumentException("Consultation invalide");
        if (c.getPatient() == null)       throw new IllegalArgumentException("Le patient est obligatoire");
        if (c.getMedecin() == null)       throw new IllegalArgumentException("Le médecin est obligatoire");
        if (c.getRendezVous() == null)    throw new IllegalArgumentException("Le rendez-vous est obligatoire");
        if (c.getDiagnostic() == null || c.getDiagnostic().isBlank())
            throw new IllegalArgumentException("Le diagnostic est obligatoire");
    }
}