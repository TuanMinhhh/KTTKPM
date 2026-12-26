package com.laundry.payment.integration;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Mô phỏng API của ngân hàng (Adaptee của mẫu Adapter).
 * Giao diện của nó (liệt kê giao dịch tiền vào của một số tài khoản, số tiền kiểu "creditVnd",
 * nội dung "remark") khác với BankGateway mà hệ thống mong muốn.
 */
@Component
public class ExternalBankApi {
    public record IncomingTxn(String txnRef, String accountNo, long creditVnd, String remark) {}

    private final List<IncomingTxn> incoming = new ArrayList<>();
    private int counter;

    /** Danh sách giao dịch tiền vào của một tài khoản. */
    public synchronized List<IncomingTxn> listIncoming(String accountNo) {
        return incoming.stream().filter(t -> t.accountNo().equals(accountNo)).toList();
    }

    /** Dùng khi demo/kiểm thử: giả lập khách quét QR và chuyển tiền vào tài khoản. */
    public synchronized IncomingTxn simulateIncoming(String accountNo, long creditVnd, String remark) {
        counter++;
        IncomingTxn t = new IncomingTxn(String.format("FT%06d", counter), accountNo, creditVnd, remark);
        incoming.add(t);
        return t;
    }
}
