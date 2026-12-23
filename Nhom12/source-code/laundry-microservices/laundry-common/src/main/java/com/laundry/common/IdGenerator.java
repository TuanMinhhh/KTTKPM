package com.laundry.common;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Sinh mã định danh dạng tiền tố + số thứ tự, ví dụ DH001, KH002. Mỗi service có bộ đếm riêng. */
public final class IdGenerator {
    private static final Map<String, AtomicInteger> COUNTERS = new ConcurrentHashMap<>();

    private IdGenerator() {}

    public static String next(String prefix) {
        int n = COUNTERS.computeIfAbsent(prefix, k -> new AtomicInteger()).incrementAndGet();
        return String.format("%s%03d", prefix, n);
    }

    public static void reset() {
        COUNTERS.clear();
    }
}
