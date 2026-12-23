package com.laundry.notification.integration;

import com.laundry.notification.domain.SmsSender;
import org.springframework.stereotype.Component;

/** Mẫu Adapter: đổi số nội địa (0901...) sang dạng +84901... và dịch mã HTTP trả về thành true/false. */
@Component
public class SmsSenderAdapter implements SmsSender {
    private final ExternalSmsApi api;

    public SmsSenderAdapter(ExternalSmsApi api) {
        this.api = api;
    }

    @Override
    public boolean send(String phone, String text) {
        if (phone == null) {
            return false;
        }
        String msisdn = phone.startsWith("0") ? "+84" + phone.substring(1) : phone;
        return api.sendText(msisdn, text) == 200;
    }
}
