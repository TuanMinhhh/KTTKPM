package com.laundry.integration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Mô phỏng API gửi SMS bên ngoài (Adaptee): yêu cầu số điện thoại dạng quốc tế +84... */
public class ExternalSmsApi {
    private final List<String> outbox = new ArrayList<>();
    private boolean failing;

    public void setFailing(boolean failing) { this.failing = failing; }

    public int sendText(String msisdn, String body) {
        if (failing) return 500;
        if (msisdn == null || !msisdn.startsWith("+")) return 400;
        outbox.add(msisdn + " | " + body);
        return 200;
    }

    public List<String> outbox() { return Collections.unmodifiableList(outbox); }
}
