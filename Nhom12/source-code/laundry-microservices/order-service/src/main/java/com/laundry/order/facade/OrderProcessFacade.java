package com.laundry.order.facade;

import com.laundry.common.BusinessException;
import com.laundry.common.RemoteServiceException;
import com.laundry.common.security.AccessLevel;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.ModuleId;
import com.laundry.order.client.BranchClient;
import com.laundry.order.client.PaymentClient;
import com.laundry.order.client.ProcessingClient;
import com.laundry.order.domain.Customer;
import com.laundry.order.domain.Order;
import com.laundry.order.domain.OrderBuilder;
import com.laundry.order.service.CustomerService;
import com.laundry.order.service.OrderService;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Mẫu Facade: một điểm vào đơn giản cho các thao tác cần phối hợp nhiều service.
 *  - receiveOrder: OrderService (lưu đơn, tự gọi branch-service kiểm tra chi nhánh) → processing-service.
 *  - pay: lấy tổng tiền đã chụp của đơn → payment-service (tiền mặt, hoặc xác nhận chuyển khoản với ngân hàng).
 *  - transferInfo: thông tin chuyển khoản + mã QR theo tổng tiền đã chụp.
 *  - summary: gộp dữ liệu đơn, khách hàng, chi nhánh (branch-service), xử lý (processing-service), thanh toán (payment-service).
 *  - search: lọc đơn theo khách hàng (dữ liệu của order-service) và trạng thái xử lý (hỏi processing-service).
 * Facade chỉ điều phối; quy tắc nghiệp vụ nằm ở OrderBuilder, OrderService và các service khác.
 */
@Component
public class OrderProcessFacade {
    private static final Set<String> METHODS = Set.of("CASH", "BANK_TRANSFER");
    private static final Set<String> STATUSES = Set.of("RECEIVED", "WASHING", "IRONING", "READY", "DELIVERING", "COMPLETED");

    private final OrderService orders;
    private final CustomerService customers;
    private final BranchClient branches;
    private final ProcessingClient processing;
    private final PaymentClient payments;
    private final AuthorizationService auth;

    public OrderProcessFacade(OrderService orders, CustomerService customers, BranchClient branches,
                              ProcessingClient processing, PaymentClient payments, AuthorizationService auth) {
        this.orders = orders;
        this.customers = customers;
        this.branches = branches;
        this.processing = processing;
        this.payments = payments;
        this.auth = auth;
    }

    /**
     * Tiếp nhận đơn: tạo đơn rồi yêu cầu processing-service khởi tạo hồ sơ xử lý
     * (kéo theo thông báo cho khách và hồ sơ giao nhận nếu giao tận nhà).
     * Đơn được ghi ở hai service nên cần BÙ TRỪ: nếu processing-service lỗi thì hủy đơn vừa tạo
     * (dạng đơn giản của mẫu Saga điều phối tập trung).
     */
    public Order receiveOrder(CurrentUser actor, OrderBuilder builder) {
        Order order = orders.create(actor, builder);
        Customer c = customers.get(order.customerId());
        try {
            processing.start(new ProcessingClient.StartRequest(order.id(), c.id(), c.phone(), order.branchId(),
                order.requiresIroning(), order.homeDelivery(), order.deliveryAddress()));
        } catch (RuntimeException e) {
            orders.discard(order.id());
            throw e;
        }
        return order;
    }

    /** Thanh toán: Facade lấy tổng tiền đã chụp của đơn rồi gửi sang payment-service (payment-service tự kiểm tra quyền M06). */
    public PaymentClient.Payment pay(CurrentUser actor, String orderId, String method) {
        if (method == null || !METHODS.contains(method)) {
            throw new BusinessException("Phương thức thanh toán không hợp lệ (CASH hoặc BANK_TRANSFER).");
        }
        Order order = orders.get(actor, orderId);
        return payments.pay(new PaymentClient.PayRequest(order.id(), order.total(), method));
    }

    /** Chuyển khoản bước 1: lấy thông tin chuyển khoản và mã QR với đúng tổng tiền đã chụp của đơn. */
    public PaymentClient.TransferInfo transferInfo(CurrentUser actor, String orderId) {
        Order order = orders.get(actor, orderId);
        return payments.transferInfo(new PaymentClient.TransferRequest(order.id(), order.total()));
    }

    /** Tổng hợp thông tin từ nhiều service. Service nào không phản hồi thì vẫn trả phần còn lại. */
    public OrderSummary summary(CurrentUser actor, String orderId) {
        Order o = orders.get(actor, orderId);
        Customer c = customers.get(o.customerId());
        String branchName = o.branchId();
        try {
            branchName = branches.get(o.branchId()).name();
        } catch (RuntimeException ignored) {
            // branch-service không phản hồi: hiển thị mã chi nhánh
        }
        String processingCode = "UNKNOWN";
        String processingStatus;
        try {
            ProcessingClient.Processing p = processing.get(orderId);
            processingCode = p.status();
            processingStatus = p.statusLabel();
        } catch (RuntimeException e) {
            processingStatus = unavailable(e, "processing-service");
        }
        String paymentCode = "UNKNOWN";
        String paymentStatus;
        long paid = 0;
        try {
            PaymentClient.PaymentStatus p = payments.statusOf(orderId);
            paymentCode = p.status();
            paymentStatus = p.statusLabel();
            paid = p.paidAmount();
        } catch (RuntimeException e) {
            paymentStatus = unavailable(e, "payment-service");
        }
        return new OrderSummary(o.id(), c.name(), c.phone(), branchName, o.method().label(), o.total(), o.lines(),
            processingCode, processingStatus, paymentCode, paymentStatus, paid);
    }

    /** Phân biệt "không có quyền xem" với "service không phản hồi" khi gộp dữ liệu. */
    private static String unavailable(RuntimeException e, String service) {
        if (e instanceof RemoteServiceException r && (r.status() == 401 || r.status() == 403)) {
            return "Không có quyền xem";
        }
        return "Không xác định (" + service + " không phản hồi)";
    }

    /**
     * Lọc danh sách đơn theo khách hàng và/hoặc trạng thái xử lý (để trống = không lọc theo tiêu chí đó).
     * Khách hàng nằm ngay trong đơn nên order-service tự lọc; trạng thái xử lý thuộc processing-service (QĐ07)
     * nên Facade hỏi processing-service rồi giữ lại những đơn có trạng thái cần tìm.
     */
    public List<Order> search(CurrentUser actor, String customerId, String status) {
        List<Order> result = orders.all(actor);
        if (customerId != null && !customerId.isBlank()) {
            result = result.stream().filter(o -> o.customerId().equals(customerId)).toList();
        }
        if (status != null && !status.isBlank()) {
            if (!STATUSES.contains(status)) {
                throw new BusinessException("Trạng thái không hợp lệ (RECEIVED, WASHING, IRONING, READY, DELIVERING hoặc COMPLETED).");
            }
            Set<String> matched = processing.all().stream()
                .filter(p -> status.equals(p.status()))
                .map(ProcessingClient.Processing::orderId)
                .collect(Collectors.toSet());
            result = result.stream().filter(o -> matched.contains(o.id())).toList();
        }
        return result;
    }

    public List<Order> customerHistory(CurrentUser actor, String customerId) {
        auth.require(actor, ModuleId.M02, AccessLevel.VIEW);
        customers.get(customerId);
        return orders.byCustomer(customerId);
    }
}
