package com.laundry.data;

import com.laundry.business.staff.Employee;
import com.laundry.business.staff.EmployeeRepository;
import java.util.List;
import java.util.Optional;

public class InMemoryEmployeeRepository extends InMemoryStore<Employee> implements EmployeeRepository {
    @Override public Employee save(Employee e) { return put(e.id(), e); }
    @Override public Optional<Employee> findById(String id) { return get(id); }
    @Override public List<Employee> findAll() { return values(); }
}
