package interpreter.model.adt;

import interpreter.exceptions.ADTException;

import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K, V> implements IDictionary<K, V> {

    private final Map<K, V> dictionary;

    public MyDictionary() {
        this.dictionary = new HashMap<>();
    }

    @Override
    public synchronized boolean isDefined(K key) {
        return dictionary.containsKey(key);
    }

    @Override
    public synchronized V lookup(K key) throws ADTException {
        if (!isDefined(key)) {
            throw new ADTException(
                    "Key " + key + " is not defined"
            );
        }

        return dictionary.get(key);
    }

    @Override
    public synchronized void put(K key, V value) {
        dictionary.put(key, value);
    }

    @Override
    public synchronized void update(K key, V value)
            throws ADTException {

        if (!isDefined(key)) {
            throw new ADTException(
                    "Cannot update undefined key: " + key
            );
        }

        dictionary.put(key, value);
    }

    @Override
    public synchronized void remove(K key)
            throws ADTException {

        if (!dictionary.containsKey(key)) {
            throw new ADTException(
                    "Key is not defined: " + key
            );
        }

        dictionary.remove(key);
    }

    @Override
    public synchronized Map<K, V> toMap() {
        return Map.copyOf(dictionary);
    }

    @Override
    public synchronized IDictionary<K, V> copy() {
        MyDictionary<K, V> result = new MyDictionary<>();
        result.dictionary.putAll(dictionary);
        return result;
    }

    @Override
    public synchronized String toString() {
        return dictionary.toString();
    }
}