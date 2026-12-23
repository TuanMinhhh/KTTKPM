package com.laundry.business.notification;

/** Giao diện gửi tin nhắn mà hệ thống mong muốn; Adapter chuyển sang API SMS bên ngoài. */
public interface SmsSender {
    boolean send(String phone, String text);
}
