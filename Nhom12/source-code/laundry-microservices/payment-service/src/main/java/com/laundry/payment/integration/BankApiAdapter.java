package com.laundry.payment.integration;

import com.laundry.payment.domain.BankGateway;
import com.laundry.payment.domain.TransferInfo;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

/** Mẫu Adapter: đưa ExternalBankApi về giao diện BankGateway của hệ thống. */
@Component
public class BankApiAdapter implements BankGateway {
    private final ExternalBankApi api;

    public BankApiAdapter(ExternalBankApi api) {
        this.api = api;
    }

    @Override
    public TransferCheck checkTransfer(String content, long amount) {
        String key = content.toUpperCase(Locale.ROOT);
        List<ExternalBankApi.IncomingTxn> matched = api.listIncoming(TransferInfo.ACCOUNT_NO).stream()
            .filter(t -> t.remark() != null && t.remark().toUpperCase(Locale.ROOT).contains(key))
            .toList();
        long received = matched.stream().mapToLong(ExternalBankApi.IncomingTxn::creditVnd).sum();
        if (matched.isEmpty()) {
            return new TransferCheck(false, null, "Ngân hàng chưa nhận được tiền chuyển khoản.");
        }
        if (received < amount) {
            return new TransferCheck(false, null, String.format(Locale.forLanguageTag("vi-VN"), "Ngân hàng mới nhận %,d đ, còn thiếu %,d đ.", received, amount - received));
        }
        return new TransferCheck(true, matched.get(matched.size() - 1).txnRef(), "Ngân hàng đã xác nhận nhận đủ tiền.");
    }
}
