package com.speechify;

/**
 *
 * Use the provided com.speechify.LRUCacheProviderTest in `src/test/java/LruCacheTest.java` to validate your
 * implementation.
 *
 * You may:
 *  - Read online API references for Java standard library or JVM collections.
 * You must not:
 *  - Read guides about how to code an LRU cache.
 */
import java.util.*;

public class LRUCacheProvider {
    public static <T> LRUCache<T> createLRUCache(CacheLimits options) {
        int max = Math.max(1, options.getMaxItemsCount());
        Map<String, T> map = new LinkedHashMap<>(16, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<String, T> e) {
                return size() > max;
            }
        };
        return new LRUCache<>() {
            public T get(String key) { return map.get(key); }
            public void set(String key, T value) { map.put(key, value); }
        };
    }
}
