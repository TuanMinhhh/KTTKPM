package com.laundry.business.facade;

import com.laundry.business.order.ReceiveMethod;
import com.laundry.business.payment.PaymentStatus;
import com.laundry.business.processing.StatusCode;

/** Thông tin tổng hợp của đơn hàng: trạng thái xử lý và trạng thái thanh toán hiển thị độc lập (QĐ07). */
public record OrderSummary(String orderId, String customerName, String branchName, ReceiveMethod method,
                           long total, StatusCode processing, PaymentStatus payment) {}
