package com.laundry.order.client;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Gọi REST sang branch-service. */
@FeignClient(name = "branch-service")
public interface BranchClient {

    @GetMapping("/api/branches/{id}")
    Branch get(@PathVariable("id") String id);

    @GetMapping("/api/branches")
    List<Branch> all();

    record Branch(String id, String name, String address, String phone, boolean active) {}
}
