package com.nayepankh.util;

import java.util.List;
import java.util.function.ToIntFunction;

/** Computes the next available integer ID for a collection of records. */
public final class IdGenerator {

    private IdGenerator() { }

    public static <T> int nextId(List<T> records, ToIntFunction<T> idExtractor) {
        int max = 0;
        for (T r : records) {
            max = Math.max(max, idExtractor.applyAsInt(r));
        }
        return max + 1;
    }
}
