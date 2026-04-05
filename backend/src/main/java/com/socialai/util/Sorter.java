package com.socialai.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Top-down merge sort for arbitrary lists.
 * Chapter 15 – Sorting
 */
public class Sorter {

    public static <T> void sort(List<T> list, Comparator<T> comparator) {
        if (list.size() <= 1) return;
        List<T> aux = new ArrayList<>(list);
        sort(list, aux, 0, list.size() - 1, comparator);
    }

    private static <T> void sort(List<T> list, List<T> aux, int lo, int hi, Comparator<T> comparator) {
        if (hi <= lo) return;
        int mid = lo + (hi - lo) / 2;
        sort(list, aux, lo, mid, comparator);
        sort(list, aux, mid + 1, hi, comparator);
        merge(list, aux, lo, mid, hi, comparator);
    }

    private static <T> void merge(List<T> list, List<T> aux, int lo, int mid, int hi, Comparator<T> comparator) {
        for (int k = lo; k <= hi; k++) {
            aux.set(k, list.get(k));
        }
        int i = lo, j = mid + 1;
        for (int k = lo; k <= hi; k++) {
            if      (i > mid)                                         list.set(k, aux.get(j++));
            else if (j > hi)                                          list.set(k, aux.get(i++));
            else if (comparator.compare(aux.get(j), aux.get(i)) < 0) list.set(k, aux.get(j++));
            else                                                      list.set(k, aux.get(i++));
        }
    }
}
