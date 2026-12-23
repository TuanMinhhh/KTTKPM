package com.laundry.order.domain;

import java.util.List;

/**
 * Một dòng chi tiết đơn hàng. unitPrice và amount là giá TẠI THỜI ĐIỂM TẠO ĐƠN (QĐ06):
 * được sao chép từ catalog-service và lưu trong dữ liệu riêng của order-service,
 * nên catalog đổi giá sau đó không ảnh hưởng đơn cũ.
 */
public record OrderLine(String serviceId, String serviceName, String unit, double quantity,
                        long unitPrice, long amount, List<String> types) {}
