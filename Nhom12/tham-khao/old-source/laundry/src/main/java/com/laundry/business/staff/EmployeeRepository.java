package com.laundry.business.staff;

import java.util.List;
import java.util.Optional;

/** Giao diện truy cập dữ liệu nhân viên (tầng nghiệp vụ định nghĩa, tầng dữ liệu cài đặt). */
public interface EmployeeRepository {
    Employee save(Employee e);
    Optional<Employee> findById(String id);
    List<Employee> findAll();
}
