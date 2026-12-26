package com.laundry.payment.domain;

/**
 * Giao diện ngân hàng mà hệ thống mong muốn: hỏi "đã nhận đủ tiền chuyển khoản với nội dung này chưa?".
 * Adapter ở tầng tích hợp (BankApiAdapter) chuyển từ API của ngân hàng về giao diện này.
 */
public interface BankGateway {
    TransferCheck checkTransfer(String content, long amount);

    record TransferCheck(boolean received, String transactionId, String message) {}
}
