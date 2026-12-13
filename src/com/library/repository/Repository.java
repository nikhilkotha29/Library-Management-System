package com.library.repository;

import java.util.List;
import java.util.Optional;

/**
 * Generic repository contract decoupling business services from persistence mechanisms.
 */
public interface Repository<T, ID> {
    void save(ID id, T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    boolean deleteById(ID id);
    boolean existsById(ID id);
}
