package com.laundry.notification.integration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;

/** Mô phỏng API gửi SMS bên ngoài (Adaptee): yêu cầu số điện thoại dạng quốc tế +84..., trả về mã HTTP. */
@Component
public class ExternalSmsApi {
    private final List<String> outbox = new ArrayList<>();
    private boolean failing;

    public synchronized void setFailing(boolean failing) {
        this.failing = failing;
    }

    public synchronized boolean isFailing() {
        return failing;
    }

    public synchronized int sendText(String msisdn, String body) {
        if (failing) {
            return 500;
        }
        if (msisdn == null || !msisdn.startsWith("+")) {
            return 400;
        }
        outbox.add(msisdn + " | " + body);
        return 200;
    }

    public synchronized List<String> outbox() {
        return Collections.unmodifiableList(new ArrayList<>(outbox));
    }
}
