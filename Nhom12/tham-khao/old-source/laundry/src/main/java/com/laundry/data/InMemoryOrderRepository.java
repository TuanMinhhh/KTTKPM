package com.laundry.data;

import com.laundry.business.order.Order;
import com.laundry.business.order.OrderRepository;
import java.util.List;
import java.util.Optional;

public class InMemoryOrderRepository extends InMemoryStore<Order> implements OrderRepository {
    @Override public Order save(Order o) { return put(o.id(), o); }
    @Override public Optional<Order> findById(String id) { return get(id); }
    @Override public List<Order> findAll() { return values(); }
}
