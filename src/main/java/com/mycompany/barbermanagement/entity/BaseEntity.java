package com.mycompany.barbermanagement.entity;

import java.util.UUID;
import javax.json.bind.annotation.JsonbTypeAdapter;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.MappedSuperclass;

/**
 * Common fields shared by all entities.
 */
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue
    @JsonbTypeAdapter(UuidAdapter.class)
    private UUID id;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
}
