package com.laundry.branch.repository;

import com.laundry.branch.domain.Branch;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/** Kho dữ liệu chi nhánh (in-memory) của branch-service. */
@Repository
public class BranchRepository {
    private final Map<String, Branch> data = new ConcurrentHashMap<>();

    public Branch save(Branch b) {
        data.put(b.id(), b);
        return b;
    }

    public Optional<Branch> findById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    public List<Branch> findAll() {
        List<Branch> list = new ArrayList<>(data.values());
        list.sort((a, b) -> a.id().compareTo(b.id()));
        return list;
    }
}
