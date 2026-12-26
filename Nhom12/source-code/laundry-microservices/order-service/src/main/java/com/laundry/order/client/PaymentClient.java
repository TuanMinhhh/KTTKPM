package com.laundry.order.client;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/** Gọi REST sang payment-service. */
@FeignClient(name = "payment-service")
public interface PaymentClient {

    @PostMapping("/api/payments")
    Payment pay(@RequestBody PayRequest request);

    @PostMapping("/api/payments/transfer-info")
    TransferInfo transferInfo(@RequestBody TransferRequest request);

    @GetMapping("/api/payments/order/{orderId}")
    PaymentStatus statusOf(@PathVariable("orderId") String orderId);

    @GetMapping("/api/payments")
    List<Payment> all();

    record PayRequest(String orderId, long amount, String method) {}

    record TransferRequest(String orderId, long amount) {}

    record TransferInfo(String bankName, String accountNo, String accountName, long amount, String content, String qrData) {}

    record Payment(String id, String orderId, String method, long amount, String status,
                   String reference, LocalDateTime time, String message) {}

    record PaymentStatus(String orderId, String status, String statusLabel, long paidAmount) {}
}
