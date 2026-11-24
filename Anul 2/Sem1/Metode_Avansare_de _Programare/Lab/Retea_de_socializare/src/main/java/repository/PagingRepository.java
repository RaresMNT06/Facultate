package repository;

import model.Entity;
import util.paging.Page;
import util.paging.Pageable;

/**
 * A repository that can also return its entities one page at a time.
 *
 * @param <ID> - the type of the id
 * @param <E>  - the type of the entities
 */
public interface PagingRepository<ID, E extends Entity<ID>> extends Repository<ID, E> {

    /**
     * @param pageable - the requested page (page number and page size)
     * @return the entities on the requested page and the total number of entities;
     * a page after the last one has no elements
     * @throws exceptions.RepositoryException if the storage cannot be accessed
     */
    Page<E> findAllOnPage(Pageable pageable);
}