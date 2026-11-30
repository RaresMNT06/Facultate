package util.observer;

import util.events.Event;

import java.util.ArrayList;
import java.util.List;

/**
 * Keeps the list of observers, so every service that extends it is Observable
 * without writing the list again (DRY).
 *
 * @param <E> - the type of the events
 */
public abstract class AbstractObservable<E extends Event> implements Observable<E> {

    private final List<Observer<E>> observers = new ArrayList<>();

    /**
     * @param observer - the observer to be notified from now on
     */
    @Override
    public void addObserver(Observer<E> observer) {
        observers.add(observer);
    }

    /**
     * @param observer - the observer that will no longer be notified
     */
    @Override
    public void removeObserver(Observer<E> observer) {
        observers.remove(observer);
    }

    /**
     * @param event - what changed; it is sent to every registered observer
     */
    @Override
    public void notifyObservers(E event) {
        observers.forEach(observer -> observer.update(event));
    }
}