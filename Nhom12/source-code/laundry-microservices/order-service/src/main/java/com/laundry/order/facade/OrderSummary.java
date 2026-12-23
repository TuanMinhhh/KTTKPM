package com.laundry.order.facade;

import com.laundry.order.domain.OrderLine;
import java.util.List;

/**
 * Thông tin tổng hợp của đơn: trạng thái xử lý và trạng thái thanh toán hiển thị độc lập (QĐ07).
 * Mã trạng thái (processingCode, paymentCode) dùng cho giao diện; nhãn tiếng Việt dùng để hiển thị.
 */
public record OrderSummary(String orderId, String customerName, String customerPhone, String branchName,
                           String method, long total, List<OrderLine> lines,
                           String processingCode, String processingStatus,
                           String paymentCode, String paymentStatus, long paidAmount) {}
