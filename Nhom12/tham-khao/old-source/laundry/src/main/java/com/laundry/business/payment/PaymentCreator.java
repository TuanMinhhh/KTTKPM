package com.laundry.business.payment;

import com.laundry.common.IdGenerator;
import java.time.LocalDateTime;

/**
 * Mẫu Factory Method (Creator): pay() là quy trình chung, createProcessor() là factory method
 * để lớp con quyết định tạo bộ xử lý thanh toán nào.
 */
public abstract class PaymentCreator {

    protected abstract PaymentProcessor createProcessor();

    public final Payment pay(String orderId, long amount) {
        PaymentProcessor processor = createProcessor();
        PaymentResult result = processor.process(orderId, amount);
        return new Payment(IdGenerator.next("TT"), orderId, processor.method(), amount,
            result.success() ? PaymentStatus.PAID : PaymentStatus.FAILED,
            result.reference(), LocalDateTime.now(), result.message());
    }
}
