package com.socialai.util;

/**
 * Linked-list based Stack (LIFO) — implementation of IStack.
 * Chapter 5 – Stacks
 */
public class Stack<T> implements IStack<T> {

    private Node<T> top;
    private int size;

    private static class Node<T> {
        final T item;
        final Node<T> next;

        Node(T item, Node<T> next) {
            this.item = item;
            this.next = next;
        }
    }

    @Override
    public void push(T item) {
        top = new Node<>(item, top);
        size++;
    }

    @Override
    public T pop() {
        if (isEmpty()) throw new IllegalStateException("Stack underflow");
        T item = top.item;
        top = top.next;
        size--;
        return item;
    }

    @Override
    public T peek() {
        if (isEmpty()) throw new IllegalStateException("Stack underflow");
        return top.item;
    }

    @Override
    public boolean isEmpty() {
        return top == null;
    }

    @Override
    public int size() {
        return size;
    }
}
