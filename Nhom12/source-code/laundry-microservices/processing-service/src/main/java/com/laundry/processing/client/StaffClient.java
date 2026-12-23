package com.laundry.processing.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Gọi REST sang staff-service để kiểm tra vai trò nhân viên khi phân công giao nhận. */
@FeignClient(name = "staff-service")
public interface StaffClient {

    @GetMapping("/api/staff/{id}")
    Employee get(@PathVariable("id") String id);

    record Employee(String id, String name, String role, String branchId) {}
}
