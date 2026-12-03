package com.github.derickfelix.bankapplication.service.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class EventSubject<E> implements Subject<E> {

    private final List<Observer<E>> observers = new CopyOnWriteArrayList<>();

    @Override
    public void attach(Observer<E> observer) {
        observers.add(observer);
    }

    @Override
    public void detach(Observer<E> observer) {
        observers.remove(observer);
    }

    public void notifyObservers(E event) {
        observers.forEach(observer -> observer.update(event));
    }

    public int observerCount() {
        return observers.size();
    }
}
