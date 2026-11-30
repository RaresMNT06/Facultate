package model;

/**
 * The status of a friend request.
 */
public enum FriendRequestStatus {
    /** the request was sent and has no answer yet */
    PENDING,
    /** the receiver accepted the request (the two users are now friends) */
    APPROVED,
    /** the receiver rejected the request */
    REJECTED
}