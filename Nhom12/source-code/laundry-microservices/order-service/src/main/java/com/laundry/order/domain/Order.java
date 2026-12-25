package com.laundry.order.domain;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Đơn hàng (bất biến). Trạng thái xử lý nằm ở processing-service, trạng thái thanh toán
 * nằm ở payment-service – hai trạng thái được quản lý độc lập (QĐ07).
 */
public record Order(String id, String customerId, String branchId, String receptionistId,
                    ReceiveMethod method, List<OrderLine> lines, long total, String note,
                    LocalDateTime appointment, String deliveryAddress,
                    LocalDateTime createdAt) {

    /** Đơn có dịch vụ là/ủi hay không (quyết định có qua bước "Đang ủi" khi xử lý). */
    public boolean requiresIroning() {
        return lines.stream().anyMatch(l -> l.types().contains("IRON"));
    }

    public boolean homeDelivery() {
        return method == ReceiveMethod.HOME_DELIVERY;
    }

    /** Gán mã đơn sau khi mọi kiểm tra đã qua (tránh nhảy số khi tạo đơn thất bại). */
    public Order withId(String newId) {
        return new Order(newId, customerId, branchId, receptionistId, method, lines, total, note,
            appointment, deliveryAddress, createdAt);
    }
}
