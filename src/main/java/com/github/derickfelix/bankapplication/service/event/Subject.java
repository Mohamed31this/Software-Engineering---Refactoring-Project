package com.github.derickfelix.bankapplication.service.event;

public interface Subject<E> {

    void attach(Observer<E> observer);

    void detach(Observer<E> observer);
}
