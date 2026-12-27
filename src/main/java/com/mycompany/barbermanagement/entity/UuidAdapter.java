package com.mycompany.barbermanagement.entity;

import java.util.UUID;
import javax.json.bind.adapter.JsonbAdapter;

/** Writes ids to JSON as plain GUID strings. */
public class UuidAdapter implements JsonbAdapter<UUID, String> {

    @Override
    public String adaptToJson(UUID id) {
        return id.toString();
    }

    @Override
    public UUID adaptFromJson(String id) {
        return UUID.fromString(id);
    }
}
