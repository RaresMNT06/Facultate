package service;

import dto.FriendRequestDTO;
import exceptions.DuplicateEntityException;
import exceptions.EntityNotFoundException;
import model.FriendRequest;
import model.FriendRequestStatus;
import model.Friendship;
import model.Tuple;
import model.User;
import repository.Repository;
import util.events.ChangeEventType;
import util.events.EntityChangeEvent;
import util.observer.AbstractObservable;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Application logic for friend requests: sending a request and answering it.
 * The friendship is saved only when the receiver approves the request.
 */
public class FriendRequestService extends AbstractObservable<EntityChangeEvent> {

    private final Repository<Long, User> userRepository;
    private final Repository<Tuple<Long, Long>, Friendship> friendshipRepository;
    private final Repository<Long, FriendRequest> requestRepository;

    /**
     * @param userRepository       - the user repository
     * @param friendshipRepository - the friendship repository
     * @param requestRepository    - the friend request repository
     */
    public FriendRequestService(Repository<Long, User> userRepository,
                                Repository<Tuple<Long, Long>, Friendship> friendshipRepository,
                                Repository<Long, FriendRequest> requestRepository) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
        this.requestRepository = requestRepository;
    }

    /**
     * sends a friend request; it is saved with the status PENDING
     *
     * @param fromId - the id of the user who sends the request
     * @param toId   - the id of the user who receives the request
     * @return the saved request, with the id received from the storage
     * @throws EntityNotFoundException        if one of the users does not exist
     * @throws IllegalArgumentException       if a user sends a request to himself
     * @throws DuplicateEntityException       if the users are already friends or there is already
     *                                        a PENDING request between them (in any direction)
     * @throws exceptions.RepositoryException if the storage cannot be accessed
     */
    public FriendRequest sendRequest(Long fromId, Long toId) {
        checkUserExists(fromId);
        checkUserExists(toId);
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("You cannot send a friend request to yourself.");
        }
        if (friendshipRepository.findOne(new Tuple<>(Math.min(fromId, toId), Math.max(fromId, toId))) != null) {
            throw new DuplicateEntityException("You are already friends.");
        }
        boolean pendingExists = requestRepository.stream()
                .anyMatch(r -> r.getStatus() == FriendRequestStatus.PENDING
                        && ((r.getFromId().equals(fromId) && r.getToId().equals(toId))
                        || (r.getFromId().equals(toId) && r.getToId().equals(fromId))));   // in orice sens
        if (pendingExists) {
            throw new DuplicateEntityException("There is already a pending request between these users.");
        }

        FriendRequest request = new FriendRequest(fromId, toId, FriendRequestStatus.PENDING,
                LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));
        requestRepository.save(request);
        notifyObservers(new EntityChangeEvent(ChangeEventType.ADD, request));
        return request;
    }

    /**
     * answers a request; only the receiver can answer, and only once;
     * if the answer is APPROVED, the friendship is saved
     *
     * @param requestId   - the id of the request
     * @param responderId - the id of the user who answers (the current user)
     * @param approve     - true to approve the request, false to reject it
     * @return the request with the new status
     * @throws EntityNotFoundException        if the request does not exist
     * @throws IllegalArgumentException       if the responder is not the receiver
     *                                        or the request was already answered
     * @throws exceptions.RepositoryException if the storage cannot be accessed
     */
    public FriendRequest respond(Long requestId, Long responderId, boolean approve) {
        FriendRequest request = Optional.ofNullable(requestRepository.findOne(requestId))
                .orElseThrow(() -> new EntityNotFoundException("Friend request " + requestId + " not found"));
        if (!request.getToId().equals(responderId)) {
            throw new IllegalArgumentException("Only the receiver can answer this request.");
        }
        if (request.getStatus() != FriendRequestStatus.PENDING) {
            throw new IllegalArgumentException("This request was already answered (" + request.getStatus() + ").");
        }

        request.setStatus(approve ? FriendRequestStatus.APPROVED : FriendRequestStatus.REJECTED);
        requestRepository.update(request);
        if (approve) {
            Friendship friendship = new Friendship(request.getFromId(), request.getToId(),
                    LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));
            friendshipRepository.save(friendship);          // prietenia apare doar la APPROVED
        }
        notifyObservers(new EntityChangeEvent(ChangeEventType.UPDATE, request));
        return request;
    }

    /**
     * @param userId - the id of the receiver
     * @return the requests received by the user (all statuses), the newest first,
     * with the name of the sender
     * @throws exceptions.RepositoryException if the storage cannot be accessed
     */
    public List<FriendRequestDTO> getReceivedRequests(Long userId) {
        return requestRepository.stream()
                .filter(r -> r.getToId().equals(userId))
                .sorted(Comparator.comparing(FriendRequest::getDate).reversed())
                .map(r -> Optional.ofNullable(userRepository.findOne(r.getFromId()))
                        .map(from -> new FriendRequestDTO(r.getId(),
                                from.getFirstName() + " " + from.getLastName(), r.getDate(), r.getStatus())))
                .flatMap(Optional::stream)                  // cererile de la useri stersi sunt ignorate
                .toList();
    }

    /**
     * @param userId - the id of the user
     * @throws EntityNotFoundException if the user does not exist
     */
    private void checkUserExists(Long userId) {
        Optional.ofNullable(userRepository.findOne(userId))
                .orElseThrow(() -> new EntityNotFoundException("User with id " + userId + " not found"));
    }
}