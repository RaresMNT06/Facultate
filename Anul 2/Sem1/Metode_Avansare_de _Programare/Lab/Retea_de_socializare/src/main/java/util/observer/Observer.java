package util.observer;

import util.events.Event;

/**
 * An object that is notified when an Observable changes.
 *
 * @param <E> - the type of the events
 */
public interface Observer<E extends Event> {

    /**
     * called by the Observable after a change
     *
     * @param event - what changed
     */
    void update(E event);
}