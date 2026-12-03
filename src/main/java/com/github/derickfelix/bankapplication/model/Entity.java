package com.github.derickfelix.bankapplication.model;

import java.util.Objects;

public abstract class Entity {

    private final Long id;
    private final String name;

    protected Entity(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isNew() {
        return id == null;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        return id != null && Objects.equals(id, ((Entity) other).id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(field + " is required");
        }
    }
}
