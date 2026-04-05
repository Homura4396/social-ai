package com.socialai.util;

public interface IHashTable<K, V> {
    V put(K key, V value);
    V get(K key);
    boolean containsKey(K key);
    V remove(K key);
    int size();
    boolean isEmpty();
}
