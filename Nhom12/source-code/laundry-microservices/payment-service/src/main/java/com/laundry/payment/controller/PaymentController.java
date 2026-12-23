package com.laundry.payment.controller;

import com.laundry.common.security.CurrentUser;
import com.laundry.payment.domain.Payment;
import com.laundry.payment.domain.PaymentMethod;
import com.laundry.payment.domain.PaymentStatus;
import com.laundry.payment.integration.ExternalPayApi;
import com.laundry.payment.service.PaymentService;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** REST API của payment-service. */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService payments;
    private final ExternalPayApi externalPayApi;

    public PaymentController(PaymentService payments, ExternalPayApi externalPayApi) {
        this.payments = payments;
        this.externalPayApi = externalPayApi;
    }

    public record PayRequest(String orderId, long amount, PaymentMethod method) {}

    public record OrderPaymentView(String orderId, String status, String statusLabel, long paidAmount, List<Payment> history) {}

    /** API nội bộ: order-service (Facade) gọi khi thu tiền một đơn (Gateway chặn khi gọi từ bên ngoài). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Payment pay(CurrentUser actor, @RequestBody PayRequest req) {
        return payments.pay(actor, req.orderId(), req.amount(), req.method());
    }

    @GetMapping
    public List<Payment> all(CurrentUser actor) {
        return payments.all(actor);
    }

    @GetMapping("/order/{orderId}")
    public OrderPaymentView ofOrder(CurrentUser actor, @PathVariable String orderId) {
        payments.requireView(actor);
        PaymentStatus s = payments.statusOf(orderId);
        return new OrderPaymentView(orderId, s.name(), s.label(), payments.paidAmount(orderId), payments.history(orderId));
    }

    /** Chỉ dùng khi demo (quản trị viên): cổng thanh toán giả lập sẽ từ chối giao dịch kế tiếp. */
    @PostMapping("/simulate/fail-next")
    public Map<String, String> failNext(CurrentUser actor) {
        payments.requireAdmin(actor);
        externalPayApi.setFailNext(true);
        return Map.of("message", "Giao dịch trực tuyến kế tiếp sẽ bị cổng thanh toán từ chối.");
    }
}
