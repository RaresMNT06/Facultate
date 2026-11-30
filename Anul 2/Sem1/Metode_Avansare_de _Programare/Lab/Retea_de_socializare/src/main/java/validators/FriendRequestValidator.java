package validators;

import exceptions.ValidationException;
import model.FriendRequest;

/**
 * Validator for friend requests. A request is valid if both user ids are present and different,
 * and the status and the date are present.
 */
public class FriendRequestValidator implements Validator<FriendRequest> {

    /**
     * all the errors are reported once, in a single ValidationException
     *
     * @param request - the request to validate
     * @throws ValidationException if the request is null or not valid
     */
    @Override
    public void validate(FriendRequest request) {
        if (request == null) {
            throw new ValidationException("Friend request cannot be null");
        }
        StringBuilder errors = new StringBuilder();
        if (request.getFromId() == null || request.getToId() == null) {
            errors.append("user ids cannot be null; ");
        } else if (request.getFromId().equals(request.getToId())) {
            errors.append("a user cannot send a request to himself; ");
        }
        if (request.getStatus() == null) {
            errors.append("status cannot be null; ");
        }
        if (request.getDate() == null) {
            errors.append("date cannot be null; ");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors.toString().trim());
        }
    }
}