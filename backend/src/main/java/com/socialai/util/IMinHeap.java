package com.socialai.util;

/**
 * ADT: Min-Heap (Priority Queue)
 *
 * Defines the operations a min-heap must support,
 * independent of any concrete implementation.
 * The "minimum" is determined by the Comparator
 * supplied at construction time.
 */
public interface IMinHeap<T> {
    /** Insert an item into the heap. */
    void insert(T item);

    /** Remove and return the minimum item. */
    T extractMin();

    /** Return the minimum item without removing it. */
    T peek();

    boolean isEmpty();

    int size();
}
