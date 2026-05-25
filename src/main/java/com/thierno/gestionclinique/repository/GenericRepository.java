package com.thierno.gestionclinique.repository;

import java.util.List;
import java.util.Optional;

/**
 * Interface générique pour les opérations CRUD de base.
 * Toutes les interfaces repository héritent de celle-ci.
 * @param <T> Le type de l'entité
 */
public interface GenericRepository<T> {
    T save(T entity);
    Optional<T> findById(Long id);
    List<T> findAll();
    T update(T entity);
    void delete(Long id);
}