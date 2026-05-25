package com.thierno.gestionclinique.service.impl;

import com.thierno.gestionclinique.model.Patient;
import com.thierno.gestionclinique.repository.PatientRepository;
import com.thierno.gestionclinique.repository.impl.PatientRepositoryImpl;
import com.thierno.gestionclinique.service.PatientService;

import java.util.List;

public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;

    public PatientServiceImpl() {
        this.patientRepository = new PatientRepositoryImpl();
    }

    @Override
    public Patient ajouterPatient(Patient patient) {
        valider(patient);
        return patientRepository.save(patient);
    }

    @Override
    public Patient modifierPatient(Patient patient) {
        valider(patient);
        if (patient.getId() == null) throw new IllegalArgumentException("ID patient manquant");
        return patientRepository.update(patient);
    }

    @Override
    public void supprimerPatient(Long id) {
        if (id == null) throw new IllegalArgumentException("ID invalide");
        patientRepository.delete(id);
    }

    @Override
    public List<Patient> rechercherPatient(String keyword) {
        if (keyword == null || keyword.isBlank()) return listerPatients();
        return patientRepository.findByNomOrPrenom(keyword.trim());
    }

    @Override
    public List<Patient> listerPatients() {
        return patientRepository.findAll();
    }

    @Override
    public Patient findById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient introuvable avec l'id : " + id));
    }


    private void valider(Patient p) {
        if (p == null)                              throw new IllegalArgumentException("Patient invalide");
        if (p.getNom() == null || p.getNom().isBlank())      throw new IllegalArgumentException("Le nom est obligatoire");
        if (p.getPrenom() == null || p.getPrenom().isBlank()) throw new IllegalArgumentException("Le prénom est obligatoire");
        if (p.getDateNaissance() == null)           throw new IllegalArgumentException("La date de naissance est obligatoire");
        if (p.getTelephone() == null || p.getTelephone().isBlank()) throw new IllegalArgumentException("Le téléphone est obligatoire");
        if (p.getSexe() == null)                    throw new IllegalArgumentException("Le sexe est obligatoire");
        if (p.getAdresse() == null || p.getAdresse().isBlank()) throw new IllegalArgumentException("L'adresse est obligatoire");
    }
}