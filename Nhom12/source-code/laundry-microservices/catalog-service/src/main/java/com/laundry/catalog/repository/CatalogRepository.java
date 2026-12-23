package com.laundry.catalog.repository;

import com.laundry.catalog.domain.ServiceComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/** Kho dữ liệu dịch vụ và gói dịch vụ (in-memory) của catalog-service. */
@Repository
public class CatalogRepository {
    private final Map<String, ServiceComponent> data = new ConcurrentHashMap<>();

    public ServiceComponent save(ServiceComponent s) {
        data.put(s.id(), s);
        return s;
    }

    public Optional<ServiceComponent> findById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    public List<ServiceComponent> findAll() {
        List<ServiceComponent> list = new ArrayList<>(data.values());
        list.sort((a, b) -> a.id().compareTo(b.id()));
        return list;
    }
}
