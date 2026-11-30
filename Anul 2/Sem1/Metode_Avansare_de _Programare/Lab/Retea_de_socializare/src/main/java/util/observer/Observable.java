package util.observer;

import util.events.Event;

/**
 * An object that notifies its observers when it changes (the subject of the Observer pattern).
 *
 * @param <E> - the type of the events
 */
public interface Observable<E extends Event> {

    /**
     * @param observer - the observer to be notified from now on
     */
    void addObserver(Observer<E> observer);

    /**
     * @param observer - the observer that will no longer be notified
     */
    void removeObserver(Observer<E> observer);

    /**
     * notifies all the registered observers
     *
     * @param event - what changed
     */
    void notifyObservers(E event);
}