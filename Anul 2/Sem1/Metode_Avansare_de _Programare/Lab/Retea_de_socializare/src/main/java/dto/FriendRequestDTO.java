package dto;

import model.FriendRequestStatus;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Data shown in the table of received requests: the request id, the name of the sender,
 * the date and the status (a display object, not an entity).
 */
public class FriendRequestDTO {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final Long id;
    private final String fromName;
    private final LocalDateTime date;
    private final FriendRequestStatus status;

    /**
     * @param id       - the id of the request
     * @param fromName - the first and last name of the sender
     * @param date     - when the request was sent
     * @param status   - the status of the request
     */
    public FriendRequestDTO(Long id, String fromName, LocalDateTime date, FriendRequestStatus status) {
        this.id = id;
        this.fromName = fromName;
        this.date = date;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getFromName() {
        return fromName;
    }

    public FriendRequestStatus getStatus() {
        return status;
    }

    /**
     * @return the date of the request as text, e.g. 30.11.2026 10:15
     */
    public String getFormattedDate() {
        return date.format(FORMAT);
    }
}