package com.laundry.processing.controller;

import com.laundry.common.security.CurrentUser;
import com.laundry.processing.domain.Delivery;
import com.laundry.processing.domain.GpsPoint;
import com.laundry.processing.service.DeliveryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST API giao nhận và GPS (M05). */
@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {
    private final DeliveryService deliveries;

    public DeliveryController(DeliveryService deliveries) {
        this.deliveries = deliveries;
    }

    public record AssignRequest(String courierId) {}

    public record DeliveryView(String orderId, String branchId, String pickupAddress, String returnAddress,
                               String courierId, String status, String statusLabel, List<GpsPoint> track) {
        static DeliveryView of(Delivery d) {
            return new DeliveryView(d.orderId(), d.branchId(), d.pickupAddress(), d.returnAddress(),
                d.courierId(), d.status().name(), d.status().label(), d.track());
        }
    }

    @GetMapping
    public List<DeliveryView> all(CurrentUser actor) {
        return deliveries.all(actor).stream().map(DeliveryView::of).toList();
    }

    @GetMapping("/{orderId}")
    public DeliveryView get(CurrentUser actor, @PathVariable String orderId) {
        return DeliveryView.of(deliveries.find(actor, orderId));
    }

    @PutMapping("/{orderId}/assign")
    public DeliveryView assign(CurrentUser actor, @PathVariable String orderId, @RequestBody AssignRequest req) {
        return DeliveryView.of(deliveries.assign(actor, orderId, req.courierId()));
    }

    @PutMapping("/{orderId}/pickup")
    public DeliveryView pickUp(CurrentUser actor, @PathVariable String orderId) {
        return DeliveryView.of(deliveries.markPickedUp(actor, orderId));
    }

    @PutMapping("/{orderId}/deliver")
    public DeliveryView deliver(CurrentUser actor, @PathVariable String orderId) {
        return DeliveryView.of(deliveries.markDelivered(actor, orderId));
    }

    @GetMapping("/{orderId}/track")
    public List<GpsPoint> track(CurrentUser actor, @PathVariable String orderId) {
        return deliveries.track(actor, orderId);
    }
}
