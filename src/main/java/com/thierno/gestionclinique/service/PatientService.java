package com.thierno.gestionclinique.service;

import com.thierno.gestionclinique.model.Patient;

import java.util.List;

public interface PatientService {
    Patient ajouterPatient(Patient patient);
    Patient modifierPatient(Patient patient);
    void supprimerPatient(Long id);
    List<Patient> rechercherPatient(String keyword);
    List<Patient> listerPatients();
    Patient findById(Long id);
}