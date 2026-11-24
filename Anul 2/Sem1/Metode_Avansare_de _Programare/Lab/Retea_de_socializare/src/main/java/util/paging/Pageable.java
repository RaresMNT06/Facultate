package util.paging;


/**
 * Describes which page is requested: the page number (starting from 0) and the page size.
 */
public class Pageable {

    private final int pageNumber;
    private final int pageSize;

    /**
     * @param pageNumber - the number of the page, starting from 0; must not be negative
     * @param pageSize   - the number of elements on a page; must be positive
     * @throws IllegalArgumentException if pageNumber &lt; 0 or pageSize &lt;= 0
     */
    public Pageable(int pageNumber, int pageSize) {
        if (pageNumber < 0) {
            throw new IllegalArgumentException("pageNuber cannot be negative");
        }
        if (pageSize <= 0) {
            throw new IllegalArgumentException("pageSize must be positive");
        }
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public int getPageSize() {
        return pageSize;
    }

    /**
     * @return how many elements are skipped before this page (the OFFSET in SQL)
     */
    public int getOffset() {
        return pageNumber * pageSize;
    }
}
