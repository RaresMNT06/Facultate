package repository;

import model.FriendRequest;
import validators.Validator;

/**
 * In-memory repository for friend requests (used for MEMORY and FILE);
 * it generates the id of a new request (the largest existing id + 1).
 */
public class FriendRequestInMemoryRepository extends InMemoryRepository<Long, FriendRequest> {

    /**
     * @param validator - the validation strategy for friend requests
     */
    public FriendRequestInMemoryRepository(Validator<FriendRequest> validator) {
        super(validator);
    }

    /**
     * @return the next free id: the largest existing id + 1 (or 1 if there are no requests)
     */
    @Override
    protected Long generateId() {
        return stream()
                .mapToLong(FriendRequest::getId)
                .max()
                .orElse(0) + 1;
    }
}