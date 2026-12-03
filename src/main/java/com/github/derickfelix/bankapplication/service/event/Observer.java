package com.github.derickfelix.bankapplication.service.event;

@FunctionalInterface
public interface Observer<E> {

    void update(E event);
}
