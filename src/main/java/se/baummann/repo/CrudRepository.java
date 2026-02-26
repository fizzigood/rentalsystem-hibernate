package se.baummann.repo;

import java.util.List;
import java.util.Optional;

// Generic interface for CRUD operations, to be implemented by the abstract repository and used by all specific repositories for different entities.
public interface CrudRepository<T, ID> {

    void save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    void update(T entity);

    void delete(T entity);

}
