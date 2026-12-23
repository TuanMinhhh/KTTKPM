package com.laundry.data;

import com.laundry.business.customer.Customer;
import com.laundry.business.customer.CustomerRepository;
import java.util.List;
import java.util.Optional;

public class InMemoryCustomerRepository extends InMemoryStore<Customer> implements CustomerRepository {
    @Override public Customer save(Customer c) { return put(c.id(), c); }
    @Override public Optional<Customer> findById(String id) { return get(id); }
    @Override public Optional<Customer> findByPhone(String phone) {
        return values().stream().filter(c -> c.phone().equals(phone)).findFirst();
    }
    @Override public List<Customer> findAll() { return values(); }
}
