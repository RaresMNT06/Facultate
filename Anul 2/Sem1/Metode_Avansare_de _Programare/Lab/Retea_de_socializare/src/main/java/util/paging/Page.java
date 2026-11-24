package util.paging;

import java.util.List;

/**
 * One page of results: the elements on the page and the total number of elements.
 *
 * @param <E> - the type of the elements
 */
public class Page<E> {

    private final Iterable<E> elementsOnPage;
    private final int totalNumberOfElements;

    /**
     * @param elementsOnPage        - the elements on this page (empty after the last page)
     * @param totalNumberOfElements - the number of elements on all pages
     */
    public Page(Iterable<E> elementsOnPage, int totalNumberOfElements) {
        this.elementsOnPage = elementsOnPage;
        this.totalNumberOfElements = totalNumberOfElements;
    }

    public Iterable<E> getElementsOnPage() {
        return elementsOnPage;
    }

    public int getTotalNumberOfElements() {
        return totalNumberOfElements;
    }

    /**
     * @param pageSize - the number of elements on a page; must be positive
     * @return the number of pages (at least 1, so an empty list still shows "Page 1 / 1")
     */
    public int getTotalPages(int pageSize) {
        return Math.max(1, (totalNumberOfElements + pageSize - 1) / pageSize);
    }

    /**
     * builds one page from a list that is already in memory
     * (used only when the storage cannot paginate in SQL, e.g. FILE or MEMORY)
     *
     * @param all      - all the elements, in the order in which they are shown
     * @param pageable - the requested page
     * @param <E>      - the type of the elements
     * @return the elements on the requested page and the size of the list
     */
    public static <E> Page<E> fromList(List<E> all, Pageable pageable) {
        List<E> elementsOnPage = all.stream()
                .skip(pageable.getOffset())          // sare peste paginile de dinainte
                .limit(pageable.getPageSize())       // ia cel mult pageSize elemente
                .toList();
        return new Page<>(elementsOnPage, all.size());
    }
}