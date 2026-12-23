package com.laundry.business.order;

import com.laundry.business.catalog.ServiceType;
import java.time.LocalDateTime;
import java.util.List;

/** Đơn hàng (bất biến). Trạng thái xử lý và thanh toán được quản lý ở module khác (QĐ07). */
public record Order(String id, String customerId, String branchId, String receptionistId,
                    ReceiveMethod method, List<OrderLine> lines, long total, String note,
                    LocalDateTime appointment, String pickupAddress, String returnAddress,
                    LocalDateTime createdAt) {

    public boolean hasType(ServiceType type) {
        return lines.stream().anyMatch(l -> l.types().contains(type));
    }
}
