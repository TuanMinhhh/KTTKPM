package com.laundry.order.domain;

import com.laundry.common.BusinessException;
import com.laundry.order.client.CatalogClient;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Mẫu Builder: dựng đơn hàng từng bước.
 *  - addLine() gọi catalog-service lấy giá hiện hành rồi CHỤP LẠI vào dòng đơn (QĐ06).
 *  - build() kiểm tra QĐ01, QĐ02 và sự có mặt của khách hàng, chi nhánh, dịch vụ rồi tạo đối tượng Order bất biến.
 *    Việc chi nhánh còn hoạt động (QĐ04) cần hỏi branch-service nên do OrderService kiểm tra.
 * Mã đơn chưa được cấp ở đây; OrderService cấp mã sau khi mọi kiểm tra đã qua.
 */
public final class OrderBuilder {
    private final CatalogClient catalog;
    private String customerId;
    private String branchId;
    private String receptionistId;
    private ReceiveMethod method = ReceiveMethod.AT_STORE;
    private String pickupAddress;
    private String returnAddress;
    private LocalDateTime appointment;
    private String note;
    private final List<OrderLine> lines = new ArrayList<>();

    private OrderBuilder(CatalogClient catalog) {
        this.catalog = catalog;
    }

    public static OrderBuilder forCatalog(CatalogClient catalog) {
        return new OrderBuilder(catalog);
    }

    public OrderBuilder customer(String id) { this.customerId = id; return this; }
    public OrderBuilder branch(String id) { this.branchId = id; return this; }
    public OrderBuilder receivedBy(String employeeId) { this.receptionistId = employeeId; return this; }
    public OrderBuilder method(ReceiveMethod m) { this.method = m == null ? ReceiveMethod.AT_STORE : m; return this; }
    public OrderBuilder pickupAddress(String a) { this.pickupAddress = a; return this; }
    public OrderBuilder returnAddress(String a) { this.returnAddress = a; return this; }
    public OrderBuilder appointment(LocalDateTime t) { this.appointment = t; return this; }
    public OrderBuilder note(String n) { this.note = n; return this; }

    public OrderBuilder addLine(String serviceId, double quantity) {
        if (serviceId == null || serviceId.isBlank()) {
            throw new BusinessException("Dòng đơn phải chọn dịch vụ.");
        }
        CatalogClient.Quote q = catalog.quote(serviceId, quantity);
        lines.add(new OrderLine(q.serviceId(), q.serviceName(), q.unit(), quantity, q.unitPrice(), q.amount(), q.types()));
        return this;
    }

    public Order build() {
        if (customerId == null || customerId.isBlank()) {
            throw new BusinessException("Đơn hàng phải có khách hàng.");
        }
        if (branchId == null || branchId.isBlank()) {
            throw new BusinessException("Đơn hàng phải thuộc một chi nhánh (QĐ04).");
        }
        if (lines.isEmpty()) {
            throw new BusinessException("Đơn hàng phải có ít nhất một dịch vụ.");
        }
        if (method == ReceiveMethod.HOME_PICKUP && (isBlank(pickupAddress) || isBlank(returnAddress))) {
            throw new BusinessException("Đơn lấy đồ tận nơi phải có địa chỉ lấy đồ và địa chỉ trả đồ (QĐ02).");
        }
        long total = 0;
        for (OrderLine l : lines) {
            total = Math.addExact(total, l.amount());
        }
        boolean pickup = method == ReceiveMethod.HOME_PICKUP;
        return new Order(null, customerId, branchId, receptionistId, method,
            List.copyOf(lines), total, note, appointment,
            pickup ? pickupAddress : null, pickup ? returnAddress : null, LocalDateTime.now());
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
