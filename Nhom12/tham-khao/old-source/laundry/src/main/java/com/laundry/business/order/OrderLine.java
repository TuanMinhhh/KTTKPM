package com.laundry.business.order;

import com.laundry.business.catalog.PricingUnit;
import com.laundry.business.catalog.ServiceType;
import java.util.Set;

/** Một dòng chi tiết đơn hàng. unitPrice là giá tại thời điểm tạo đơn (QĐ06). */
public record OrderLine(String serviceId, String serviceName, PricingUnit unit, double quantity,
                        long unitPrice, long amount, Set<ServiceType> types) {}
