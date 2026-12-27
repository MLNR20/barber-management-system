package com.mycompany.barbermanagement.service;

import com.mycompany.barbermanagement.entity.BaseEntity;
import com.mycompany.barbermanagement.repository.GenericRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Reusable add, update, delete, view and edit logic for any model that extends BaseEntity.
 * Ids arrive as strings (from URLs or forms). An id that is not a GUID matches no record.
 *
 * @param <T> the model class
 */
public class GenericService<T extends BaseEntity> {

    private final GenericRepository<T, UUID> repository;

    public GenericService(GenericRepository<T, UUID> repository) {
        this.repository = repository;
    }

    /** Inserts a new record. Any id already on the model is ignored. */
    public T add(T model) {
        model.setId(null);
        return repository.save(model);
    }

    /** Replaces the record with this id. Empty if there is no such record. */
    public Optional<T> update(T model, String id) {
        return edit(id).map(existing -> {
            model.setId(existing.getId());
            return repository.update(model);
        });
    }

    /** @return true if a record was deleted */
    public boolean delete(String id) {
        return parse(id).map(repository::deleteById).orElse(false);
    }

    /** All records. */
    public List<T> view() {
        return repository.findAll();
    }

    /** One record, to fill an edit form. */
    public Optional<T> edit(String id) {
        return parse(id).flatMap(repository::findById);
    }

    private static Optional<UUID> parse(String id) {
        try {
            return Optional.of(UUID.fromString(id));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
