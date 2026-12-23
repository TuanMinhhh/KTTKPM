package com.laundry.integration;

import com.laundry.business.notification.SmsSender;

/** Mẫu Adapter: chuyển số điện thoại nội địa (0901...) sang dạng +84901... và dịch mã trả về thành boolean. */
public class SmsSenderAdapter implements SmsSender {
    private final ExternalSmsApi api;

    public SmsSenderAdapter(ExternalSmsApi api) {
        this.api = api;
    }

    @Override
    public boolean send(String phone, String text) {
        String msisdn = phone.startsWith("0") ? "+84" + phone.substring(1) : phone;
        return api.sendText(msisdn, text) == 200;
    }
}
