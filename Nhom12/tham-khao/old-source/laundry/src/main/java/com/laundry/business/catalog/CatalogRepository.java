package com.laundry.business.catalog;

import java.util.List;
import java.util.Optional;

public interface CatalogRepository {
    ServiceComponent save(ServiceComponent s);
    Optional<ServiceComponent> findById(String id);
    List<ServiceComponent> findAll();
}
