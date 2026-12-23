package com.laundry.business.customer;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository {
    Customer save(Customer c);
    Optional<Customer> findById(String id);
    Optional<Customer> findByPhone(String phone);
    List<Customer> findAll();
}
