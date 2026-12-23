package com.laundry.processing.repository;

import com.laundry.processing.domain.OrderProcessing;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/** Kho dữ liệu hồ sơ xử lý (in-memory) của processing-service. */
@Repository
public class ProcessingRepository {
    private final Map<String, OrderProcessing> data = new ConcurrentHashMap<>();

    public OrderProcessing save(OrderProcessing p) {
        data.put(p.orderId(), p);
        return p;
    }

    public Optional<OrderProcessing> findByOrderId(String orderId) {
        return Optional.ofNullable(data.get(orderId));
    }

    public List<OrderProcessing> findAll() {
        List<OrderProcessing> list = new ArrayList<>(data.values());
        list.sort((a, b) -> a.orderId().compareTo(b.orderId()));
        return list;
    }
}
