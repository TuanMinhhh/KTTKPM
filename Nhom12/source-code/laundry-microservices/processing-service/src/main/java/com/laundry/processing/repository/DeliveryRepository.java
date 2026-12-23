package com.laundry.processing.repository;

import com.laundry.processing.domain.Delivery;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/** Kho dữ liệu hồ sơ giao nhận (in-memory) của processing-service. */
@Repository
public class DeliveryRepository {
    private final Map<String, Delivery> data = new ConcurrentHashMap<>();

    public Delivery save(Delivery d) {
        data.put(d.orderId(), d);
        return d;
    }

    public Optional<Delivery> findByOrderId(String orderId) {
        return Optional.ofNullable(data.get(orderId));
    }

    public List<Delivery> findAll() {
        List<Delivery> list = new ArrayList<>(data.values());
        list.sort((a, b) -> a.orderId().compareTo(b.orderId()));
        return list;
    }
}
