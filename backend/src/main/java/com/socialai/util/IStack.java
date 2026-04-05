package com.socialai.util;

/**
 * ADT: Stack (LIFO)
 *
 * Defines the operations a stack must support,
 * independent of any concrete implementation.
 */
public interface IStack<T> {
    /** Push an item onto the top of the stack. */
    void push(T item);

    /** Remove and return the top item. */
    T pop();

    /** Return the top item without removing it. */
    T peek();

    boolean isEmpty();

    int size();
}
