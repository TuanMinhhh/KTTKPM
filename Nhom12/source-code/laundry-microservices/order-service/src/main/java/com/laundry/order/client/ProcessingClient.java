package com.laundry.order.client;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/** Gọi REST sang processing-service. */
@FeignClient(name = "processing-service")
public interface ProcessingClient {

    /** Khởi tạo hồ sơ xử lý (và hồ sơ giao nhận nếu lấy đồ tận nơi) ngay sau khi tạo đơn. */
    @PostMapping("/api/processing")
    Processing start(@RequestBody StartRequest request);

    @GetMapping("/api/processing/{orderId}")
    Processing get(@PathVariable("orderId") String orderId);

    /** Trạng thái xử lý của mọi đơn (dùng để lọc danh sách đơn theo trạng thái). */
    @GetMapping("/api/processing")
    List<Processing> all();

    record StartRequest(String orderId, String customerId, String customerPhone, String branchId,
                        boolean requiresIroning, String receiveMethod, String pickupAddress, String returnAddress) {}

    record Processing(String orderId, String status, String statusLabel) {}
}
