package com.laundry.business.processing;

/** Mẫu State: mỗi trạng thái xử lý tự quyết định trạng thái kế tiếp. */
public interface OrderState {
    StatusCode code();
    OrderState next(OrderProcessing context);
}
