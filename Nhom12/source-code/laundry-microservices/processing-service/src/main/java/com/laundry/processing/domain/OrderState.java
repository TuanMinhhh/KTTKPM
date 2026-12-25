package com.laundry.processing.domain;

import com.laundry.common.security.Role;

/**
 * Mẫu State: mỗi trạng thái xử lý tự quyết định trạng thái kế tiếp
 * và vai trò nhân viên được phép chuyển đơn sang trạng thái đó.
 */
public interface OrderState {
    StatusCode code();

    OrderState next(OrderProcessing context);

    /** Vai trò được chuyển đơn từ trạng thái này sang trạng thái kế tiếp; null nếu đây là trạng thái cuối. */
    Role performer(OrderProcessing context);
}
