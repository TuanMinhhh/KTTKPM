package com.laundry.staff.repository;

import com.laundry.staff.domain.Employee;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/** Lưu dữ liệu trong bộ nhớ. Muốn dùng CSDL thật chỉ cần viết lớp khác cài đặt EmployeeRepository. */
@Repository
public class InMemoryEmployeeRepository implements EmployeeRepository {
    private final Map<String, Employee> data = new ConcurrentHashMap<>();

    @Override
    public Employee save(Employee e) {
        data.put(e.id(), e);
        return e;
    }

    @Override
    public Optional<Employee> findById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public Optional<Employee> findByUsername(String username) {
        return data.values().stream().filter(e -> e.username().equalsIgnoreCase(username)).findFirst();
    }

    @Override
    public List<Employee> findAll() {
        List<Employee> list = new ArrayList<>(data.values());
        list.sort((a, b) -> a.id().compareTo(b.id()));
        return list;
    }
}
