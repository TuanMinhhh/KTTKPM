package com.laundry.order.controller;

import com.laundry.common.security.CurrentUser;
import com.laundry.order.client.PaymentClient;
import com.laundry.order.domain.Order;
import com.laundry.order.domain.OrderBuilder;
import com.laundry.order.domain.ReceiveMethod;
import com.laundry.order.facade.OrderProcessFacade;
import com.laundry.order.facade.OrderSummary;
import com.laundry.order.service.OrderService;
import com.laundry.order.service.ReportService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API đơn hàng (M03) và báo cáo (M10).
 * Controller chỉ chuyển dữ liệu yêu cầu thành lời gọi Builder/Facade/Service, không chứa quy tắc nghiệp vụ.
 */
@RestController
public class OrderController {
    private final OrderService orders;
    private final OrderProcessFacade facade;
    private final ReportService reports;

    public OrderController(OrderService orders, OrderProcessFacade facade, ReportService reports) {
        this.orders = orders;
        this.facade = facade;
        this.reports = reports;
    }

    public record LineRequest(String serviceId, double quantity) {}

    public record CreateOrderRequest(String customerId, String branchId, ReceiveMethod method,
                                     String deliveryAddress, LocalDateTime appointment,
                                     String note, List<LineRequest> lines) {}

    public record PayRequest(String method) {}

    @PostMapping("/api/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public Order create(CurrentUser actor, @RequestBody CreateOrderRequest req) {
        OrderBuilder b = orders.newOrder(actor)          // kiểm tra quyền trước khi gọi catalog-service
            .customer(req.customerId())
            .branch(req.branchId())
            .method(req.method())
            .deliveryAddress(req.deliveryAddress())
            .appointment(req.appointment())
            .note(req.note());
        if (req.lines() != null) {
            for (LineRequest l : req.lines()) {
                b.addLine(l.serviceId(), l.quantity());
            }
        }
        return facade.receiveOrder(actor, b);
    }

    /** Danh sách đơn; lọc tùy chọn theo khách hàng (?customerId=KH001) và trạng thái xử lý (?status=WASHING). */
    @GetMapping("/api/orders")
    public List<Order> all(CurrentUser actor,
                           @RequestParam(name = "customerId", required = false) String customerId,
                           @RequestParam(name = "status", required = false) String status) {
        return facade.search(actor, customerId, status);
    }

    @GetMapping("/api/orders/{id}")
    public Order get(CurrentUser actor, @PathVariable String id) {
        return orders.get(actor, id);
    }

    @GetMapping("/api/orders/{id}/summary")
    public OrderSummary summary(CurrentUser actor, @PathVariable String id) {
        return facade.summary(actor, id);
    }

    /** Chuyển khoản: thông tin tài khoản, số tiền, nội dung và dữ liệu mã QR cho khách quét. */
    @GetMapping("/api/orders/{id}/transfer-qr")
    public PaymentClient.TransferInfo transferQr(CurrentUser actor, @PathVariable String id) {
        return facade.transferInfo(actor, id);
    }

    @PostMapping("/api/orders/{id}/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentClient.Payment pay(CurrentUser actor, @PathVariable String id, @RequestBody PayRequest req) {
        return facade.pay(actor, id, req.method());
    }

    @GetMapping("/api/reports/branches")
    public List<ReportService.BranchReport> branchReport(CurrentUser actor) {
        return reports.byBranch(actor);
    }

    @GetMapping("/api/reports/service-usage")
    public Map<String, Integer> serviceUsage(CurrentUser actor) {
        return reports.serviceUsage(actor);
    }
}
