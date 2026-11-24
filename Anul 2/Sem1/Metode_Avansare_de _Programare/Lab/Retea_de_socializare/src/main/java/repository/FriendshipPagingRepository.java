package repository;

import model.Friendship;
import model.Tuple;
import model.User;
import util.paging.Page;
import util.paging.Pageable;

/**
 * A friendship repository that can also return the friends of a user one page at a time.
 */
public interface FriendshipPagingRepository extends Repository<Tuple<Long, Long>, Friendship> {

    /**
     * @param userId   - the id of the user; must not be null
     * @param pageable - the requested page (page number and page size)
     * @return the friends on the page and the total number of friends of the user
     * @throws IllegalArgumentException       if userId is null
     * @throws exceptions.RepositoryException if the storage cannot be accessed
     */
    Page<User> findFriendsOnPage(Long userId, Pageable pageable);
}