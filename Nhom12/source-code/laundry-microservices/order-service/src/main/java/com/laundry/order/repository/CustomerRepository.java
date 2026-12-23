package com.laundry.order.repository;

import com.laundry.order.domain.Customer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/** Kho dữ liệu khách hàng (in-memory) của order-service. */
@Repository
public class CustomerRepository {
    private final Map<String, Customer> data = new ConcurrentHashMap<>();

    public Customer save(Customer c) {
        data.put(c.id(), c);
        return c;
    }

    public Optional<Customer> findById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    public Optional<Customer> findByPhone(String phone) {
        return data.values().stream().filter(c -> c.phone().equals(phone)).findFirst();
    }

    public List<Customer> findAll() {
        List<Customer> list = new ArrayList<>(data.values());
        list.sort((a, b) -> a.id().compareTo(b.id()));
        return list;
    }
}
