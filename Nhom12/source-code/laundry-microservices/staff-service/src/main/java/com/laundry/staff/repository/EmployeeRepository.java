package com.laundry.staff.repository;

import com.laundry.staff.domain.Employee;
import java.util.List;
import java.util.Optional;

/** Kho dữ liệu riêng của staff-service (Database per Service). */
public interface EmployeeRepository {
    Employee save(Employee e);
    Optional<Employee> findById(String id);
    Optional<Employee> findByUsername(String username);
    List<Employee> findAll();
}
