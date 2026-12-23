package com.laundry.notification.domain;

/** Giao diện gửi tin nhắn mà hệ thống mong muốn (Target của mẫu Adapter). */
public interface SmsSender {
    boolean send(String phone, String text);
}
