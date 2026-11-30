package util.events;

/**
 * What happened to an entity.
 */
public enum ChangeEventType {
    /** an entity was added */
    ADD,
    /** an entity was modified */
    UPDATE,
    /** an entity was deleted */
    DELETE
}