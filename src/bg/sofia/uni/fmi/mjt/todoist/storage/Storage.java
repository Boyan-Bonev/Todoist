package bg.sofia.uni.fmi.mjt.todoist.storage;

public interface Storage<T, U> {

    /**
     * Adds a single data element to the storage.
     *
     * @param data - the data element to add.
     * @throws IllegalArgumentException if the data is null.
     * @return true if it is not yet contained, false otherwise.
     */
    boolean add(T data);

    /**
     * Removes a specific data element from the storage.
     *
     * @param data - the data element to remove.
     * @return true if the element was found and removed, false otherwise.
     */
    boolean remove(T data);

    /**
     * @return all data elements in the structure that the implementation has
     */
    U getFullData();

    /**
     * Checks if the storage contains the specified element.
     *
     * @param data - the element to check for.
     * @return true if it is contained, false otherwise.
     */
    boolean contains(T data);

    /**
     * Returns a reference to the given element if it exists.
     *
     * @param data - the data element to find.
     * @return reference to the data element, null otherwise.
     */
    T find(T data);


}