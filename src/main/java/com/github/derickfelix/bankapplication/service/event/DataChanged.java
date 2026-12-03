package com.github.derickfelix.bankapplication.service.event;

public record DataChanged<T>(Kind kind, T entity) {

    public enum Kind { SAVED, DELETED }
}
