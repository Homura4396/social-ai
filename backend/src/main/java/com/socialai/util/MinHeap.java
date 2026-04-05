package com.socialai.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Array-based binary min-heap implementation of IMinHeap.
 * Chapter 15/16 – Sorting / Priority Queues
 *
 * The heap invariant: every node is <= its children
 * according to the supplied comparator.
 */
public class MinHeap<T> implements IMinHeap<T> {

    private final List<T> heap;
    private final Comparator<T> comparator;

    public MinHeap(Comparator<T> comparator) {
        this.heap = new ArrayList<>();
        this.comparator = comparator;
    }

    @Override
    public void insert(T item) {
        heap.add(item);
        siftUp(heap.size() - 1);
    }

    @Override
    public T extractMin() {
        if (isEmpty()) throw new IllegalStateException("Heap is empty");
        T min = heap.get(0);
        T last = heap.remove(heap.size() - 1);
        if (!isEmpty()) {
            heap.set(0, last);
            siftDown(0);
        }
        return min;
    }

    @Override
    public T peek() {
        if (isEmpty()) throw new IllegalStateException("Heap is empty");
        return heap.get(0);
    }

    @Override
    public boolean isEmpty() {
        return heap.isEmpty();
    }

    @Override
    public int size() {
        return heap.size();
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    /** Bubble item at index i up until heap invariant is restored. */
    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (comparator.compare(heap.get(i), heap.get(parent)) < 0) {
                swap(i, parent);
                i = parent;
            } else {
                break;
            }
        }
    }

    /** Push item at index i down until heap invariant is restored. */
    private void siftDown(int i) {
        int size = heap.size();
        while (true) {
            int left     = 2 * i + 1;
            int right    = 2 * i + 2;
            int smallest = i;

            if (left  < size && comparator.compare(heap.get(left),  heap.get(smallest)) < 0) smallest = left;
            if (right < size && comparator.compare(heap.get(right), heap.get(smallest)) < 0) smallest = right;

            if (smallest == i) break;
            swap(i, smallest);
            i = smallest;
        }
    }

    private void swap(int i, int j) {
        T tmp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, tmp);
    }
}
