package com.laundry.business.order;

import com.laundry.business.catalog.CatalogApi;
import com.laundry.business.catalog.ServiceComponent;
import com.laundry.common.BusinessException;
import com.laundry.common.IdGenerator;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Mẫu Builder: dựng đơn hàng từng bước. addLine() chụp lại đơn giá hiện hành (QĐ06),
 * build() kiểm tra các quy tắc QĐ01, QĐ02, QĐ04 rồi tạo đối tượng Order bất biến.
 */
public final class OrderBuilder {
    private final CatalogApi catalog;
    private String customerId;
    private String branchId;
    private String receptionistId;
    private ReceiveMethod method = ReceiveMethod.AT_STORE;
    private String pickupAddress;
    private String returnAddress;
    private LocalDateTime appointment;
    private String note;
    private final List<OrderLine> lines = new ArrayList<>();

    private OrderBuilder(CatalogApi catalog) {
        this.catalog = catalog;
    }

    public static OrderBuilder forCatalog(CatalogApi catalog) {
        return new OrderBuilder(catalog);
    }

    public OrderBuilder customer(String id) { this.customerId = id; return this; }
    public OrderBuilder branch(String id) { this.branchId = id; return this; }
    public OrderBuilder receivedBy(String employeeId) { this.receptionistId = employeeId; return this; }
    public OrderBuilder method(ReceiveMethod m) { this.method = m; return this; }
    public OrderBuilder pickupAddress(String a) { this.pickupAddress = a; return this; }
    public OrderBuilder returnAddress(String a) { this.returnAddress = a; return this; }
    public OrderBuilder appointment(LocalDateTime t) { this.appointment = t; return this; }
    public OrderBuilder note(String n) { this.note = n; return this; }

    public OrderBuilder addLine(String serviceId, double quantity) {
        ServiceComponent s = catalog.get(serviceId);
        long amount = s.priceFor(quantity);
        lines.add(new OrderLine(s.id(), s.name(), s.unit(), quantity, s.unitPrice(), amount, s.types()));
        return this;
    }

    public Order build() {
        if (customerId == null) throw new BusinessException("Đơn hàng phải có khách hàng.");
        if (branchId == null) throw new BusinessException("Đơn hàng phải thuộc một chi nhánh (QĐ04).");
        if (lines.isEmpty()) throw new BusinessException("Đơn hàng phải có ít nhất một dịch vụ.");
        if (method == ReceiveMethod.HOME_PICKUP
                && (isBlank(pickupAddress) || isBlank(returnAddress))) {
            throw new BusinessException("Đơn lấy đồ tận nơi phải có địa chỉ lấy đồ và địa chỉ trả đồ (QĐ02).");
        }
        long total = lines.stream().mapToLong(OrderLine::amount).sum();
        return new Order(IdGenerator.next("DH"), customerId, branchId, receptionistId, method,
            List.copyOf(lines), total, note, appointment,
            method == ReceiveMethod.HOME_PICKUP ? pickupAddress : null,
            method == ReceiveMethod.HOME_PICKUP ? returnAddress : null,
            LocalDateTime.now());
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
