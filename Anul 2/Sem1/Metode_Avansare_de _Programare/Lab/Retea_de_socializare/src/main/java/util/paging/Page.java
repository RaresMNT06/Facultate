package util.paging;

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
}