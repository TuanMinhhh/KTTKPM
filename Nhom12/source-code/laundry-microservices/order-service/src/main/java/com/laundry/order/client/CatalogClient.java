package com.laundry.order.client;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/** Gọi REST sang catalog-service (tìm địa chỉ qua Eureka theo tên "catalog-service"). */
@FeignClient(name = "catalog-service")
public interface CatalogClient {

    /** Báo giá hiện hành của một dịch vụ cho một số lượng (dùng để chụp giá vào đơn – QĐ06). */
    @GetMapping("/api/catalog/services/{id}/quote")
    Quote quote(@PathVariable("id") String serviceId, @RequestParam("quantity") double quantity);

    record Quote(String serviceId, String serviceName, String unit, long unitPrice,
                 double quantity, long amount, List<String> types) {}
}
