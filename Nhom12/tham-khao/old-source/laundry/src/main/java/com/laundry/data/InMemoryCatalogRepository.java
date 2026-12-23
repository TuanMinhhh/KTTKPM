package com.laundry.data;

import com.laundry.business.catalog.CatalogRepository;
import com.laundry.business.catalog.ServiceComponent;
import java.util.List;
import java.util.Optional;

public class InMemoryCatalogRepository extends InMemoryStore<ServiceComponent> implements CatalogRepository {
    @Override public ServiceComponent save(ServiceComponent s) { return put(s.id(), s); }
    @Override public Optional<ServiceComponent> findById(String id) { return get(id); }
    @Override public List<ServiceComponent> findAll() { return values(); }
}
