package util.events;

/**
 * Event sent by a service after it changed the data: what happened (type) and to which entity (data).
 */
public class EntityChangeEvent implements Event {

    private final ChangeEventType type;
    private final Object data;

    /**
     * @param type - what happened (ADD, UPDATE, DELETE)
     * @param data - the entity that was added, modified or deleted
     */
    public EntityChangeEvent(ChangeEventType type, Object data) {
        this.type = type;
        this.data = data;
    }

    public ChangeEventType getType() {
        return type;
    }

    public Object getData() {
        return data;
    }
}