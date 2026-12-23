package com.laundry.data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Nền chung cho các Repository lưu trong bộ nhớ (thay cho cơ sở dữ liệu quan hệ ở bản demo). */
abstract class InMemoryStore<V> {
    protected final Map<String, V> data = new LinkedHashMap<>();

    protected V put(String key, V value) {
        data.put(key, value);
        return value;
    }

    protected Optional<V> get(String key) {
        return Optional.ofNullable(data.get(key));
    }

    protected List<V> values() {
        return new ArrayList<>(data.values());
    }
}
