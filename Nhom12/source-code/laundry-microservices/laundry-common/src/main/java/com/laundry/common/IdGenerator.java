package com.laundry.common;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Sinh mã định danh dạng tiền tố + số thứ tự, ví dụ DH001, KH002. Mỗi service có bộ đếm riêng.
 * Khi khởi động, Repository báo các mã đã có trong CSDL qua {@link #seen(String)} để bộ đếm
 * tiếp tục từ số lớn nhất – tránh cấp trùng mã sau khi khởi động lại service.
 */
public final class IdGenerator {
    private static final Map<String, AtomicInteger> COUNTERS = new ConcurrentHashMap<>();

    private IdGenerator() {}

    public static String next(String prefix) {
        int n = COUNTERS.computeIfAbsent(prefix, k -> new AtomicInteger()).incrementAndGet();
        return String.format("%s%03d", prefix, n);
    }

    /** Ghi nhận một mã đã tồn tại (ví dụ "DH007"): lần cấp sau của tiền tố "DH" sẽ là DH008 trở đi. */
    public static void seen(String id) {
        if (id == null || !id.matches("[A-Z]+\\d+")) {
            return;   // mã không theo dạng tiền tố + số (ví dụ bản sao "GD001-copy") thì bỏ qua
        }
        String prefix = id.replaceAll("\\d", "");
        int n = Integer.parseInt(id.substring(prefix.length()));
        COUNTERS.computeIfAbsent(prefix, k -> new AtomicInteger()).accumulateAndGet(n, Math::max);
    }

    public static void reset() {
        COUNTERS.clear();
    }
}
