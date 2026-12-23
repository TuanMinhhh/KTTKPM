package com.laundry.processing.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Hồ sơ giao nhận của một đơn lấy đồ tận nơi (QĐ02, QĐ03). */
public class Delivery {
    private final String orderId;
    private final String branchId;
    private final String pickupAddress;
    private final String returnAddress;
    private String courierId;
    private DeliveryStatus status = DeliveryStatus.PENDING;
    private final List<GpsPoint> track = new ArrayList<>();

    public Delivery(String orderId, String branchId, String pickupAddress, String returnAddress) {
        this.orderId = orderId;
        this.branchId = branchId;
        this.pickupAddress = pickupAddress;
        this.returnAddress = returnAddress;
    }

    /** Dựng lại hồ sơ giao nhận đã lưu trong CSDL (dùng bởi DeliveryRepository). */
    public static Delivery restore(String orderId, String branchId, String pickupAddress, String returnAddress,
                                   String courierId, DeliveryStatus status, List<GpsPoint> track) {
        Delivery d = new Delivery(orderId, branchId, pickupAddress, returnAddress);
        d.courierId = courierId;
        d.status = status;
        d.track.addAll(track);
        return d;
    }

    public String orderId() { return orderId; }
    public String branchId() { return branchId; }
    public String pickupAddress() { return pickupAddress; }
    public String returnAddress() { return returnAddress; }
    public String courierId() { return courierId; }
    public DeliveryStatus status() { return status; }
    public List<GpsPoint> track() { return Collections.unmodifiableList(track); }

    public void assign(String courierId) {
        this.courierId = courierId;
        this.status = DeliveryStatus.ASSIGNED;
    }

    public void markPickedUp(List<GpsPoint> points) {
        track.addAll(points);
        this.status = DeliveryStatus.PICKED_UP;
    }

    public void markDelivered(List<GpsPoint> points) {
        track.addAll(points);
        this.status = DeliveryStatus.DELIVERED;
    }
}
