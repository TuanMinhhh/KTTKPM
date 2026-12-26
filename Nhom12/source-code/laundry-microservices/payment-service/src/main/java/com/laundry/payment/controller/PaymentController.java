package com.laundry.payment.controller;

import com.laundry.common.security.CurrentUser;
import com.laundry.payment.domain.Payment;
import com.laundry.payment.domain.PaymentMethod;
import com.laundry.payment.domain.PaymentStatus;
import com.laundry.payment.domain.TransferInfo;
import com.laundry.payment.integration.ExternalBankApi;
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
    private final ExternalBankApi bankApi;

    public PaymentController(PaymentService payments, ExternalBankApi bankApi) {
        this.payments = payments;
        this.bankApi = bankApi;
    }

    public record PayRequest(String orderId, long amount, PaymentMethod method) {}
    public record TransferRequest(String orderId, long amount) {}
    public record SimulatedTransfer(long amount, String content) {}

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

    /** API nội bộ: order-service (Facade) lấy thông tin chuyển khoản + nội dung mã QR của một đơn. */
    @PostMapping("/transfer-info")
    public TransferInfo transferInfo(CurrentUser actor, @RequestBody TransferRequest req) {
        return payments.transferInfo(actor, req.orderId(), req.amount());
    }

    /** Chỉ dùng khi demo: giả lập khách quét QR và chuyển tiền vào tài khoản của cửa hàng (ngân hàng giả lập). */
    @PostMapping("/simulate/bank-transfer")
    public Map<String, String> simulateTransfer(CurrentUser actor, @RequestBody SimulatedTransfer req) {
        payments.requireView(actor);
        ExternalBankApi.IncomingTxn t = bankApi.simulateIncoming(TransferInfo.ACCOUNT_NO, req.amount(), req.content());
        return Map.of("message", "Ngân hàng giả lập đã nhận " + String.format(java.util.Locale.forLanguageTag("vi-VN"), "%,d", req.amount()) + " đ, mã giao dịch " + t.txnRef() + ".");
    }
}
