package com.laundry.business.catalog;

import java.util.List;

/** Giao diện công khai của M01 cho các module khác (nguyên tắc ISP: chỉ tra cứu). */
public interface CatalogApi {
    ServiceComponent get(String id);
    List<ServiceComponent> all();
}
