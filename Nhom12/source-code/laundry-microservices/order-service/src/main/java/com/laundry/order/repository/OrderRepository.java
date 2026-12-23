package com.laundry.order.repository;

import com.laundry.order.domain.Order;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/** Kho dữ liệu đơn hàng (in-memory) của order-service. */
@Repository
public class OrderRepository {
    private final Map<String, Order> data = new ConcurrentHashMap<>();

    public Order save(Order o) {
        data.put(o.id(), o);
        return o;
    }

    public Optional<Order> findById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    public List<Order> findAll() {
        List<Order> list = new ArrayList<>(data.values());
        list.sort((a, b) -> a.id().compareTo(b.id()));
        return list;
    }

    public void delete(String id) {
        data.remove(id);
    }
}
