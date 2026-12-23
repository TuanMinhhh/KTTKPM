package com.laundry.order.controller;

import com.laundry.common.security.CurrentUser;
import com.laundry.order.domain.Customer;
import com.laundry.order.domain.Order;
import com.laundry.order.facade.OrderProcessFacade;
import com.laundry.order.service.CustomerService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** REST API khách hàng (M02). */
@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService customers;
    private final OrderProcessFacade facade;

    public CustomerController(CustomerService customers, OrderProcessFacade facade) {
        this.customers = customers;
        this.facade = facade;
    }

    public record CustomerRequest(String name, String phone, String address) {}

    @GetMapping
    public List<Customer> search(CurrentUser actor, @RequestParam(name = "keyword", required = false) String keyword) {
        return customers.search(actor, keyword);
    }

    @GetMapping("/{id}")
    public Customer get(CurrentUser actor, @PathVariable String id) {
        return customers.get(actor, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Customer create(CurrentUser actor, @RequestBody CustomerRequest req) {
        return customers.create(actor, req.name(), req.phone(), req.address());
    }

    @PutMapping("/{id}")
    public Customer update(CurrentUser actor, @PathVariable String id, @RequestBody CustomerRequest req) {
        return customers.update(actor, id, req.name(), req.phone(), req.address());
    }

    /** Lịch sử sử dụng dịch vụ của khách hàng (FR03). */
    @GetMapping("/{id}/orders")
    public List<Order> history(CurrentUser actor, @PathVariable String id) {
        return facade.customerHistory(actor, id);
    }
}
