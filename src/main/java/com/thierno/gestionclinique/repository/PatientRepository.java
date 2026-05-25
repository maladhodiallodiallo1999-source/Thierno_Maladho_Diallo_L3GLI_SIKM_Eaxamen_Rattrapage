package com.thierno.gestionclinique.repository;

import com.thierno.gestionclinique.model.Patient;

import java.util.List;
import java.util.Optional;

public interface PatientRepository extends GenericRepository<Patient> {
    List<Patient> findByNomOrPrenom(String keyword);
    Optional<Patient> findByTelephone(String telephone);
}