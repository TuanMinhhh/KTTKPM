package com.laundry.presentation;

import com.laundry.business.catalog.CatalogService;
import com.laundry.business.delivery.Delivery;
import com.laundry.business.delivery.GpsPoint;
import com.laundry.business.facade.OrderProcessFacade;
import com.laundry.business.facade.OrderSummary;
import com.laundry.business.order.Order;
import com.laundry.business.order.OrderBuilder;
import com.laundry.business.order.OrderLine;
import com.laundry.business.payment.Payment;
import com.laundry.business.payment.PaymentMethod;
import com.laundry.business.processing.StatusChange;
import com.laundry.business.staff.Employee;
import com.laundry.common.Money;

/** Controller mỏng: nhận yêu cầu từ giao diện, gọi Facade và trình bày kết quả. Không chứa nghiệp vụ. */
public class OrderController {
    private final OrderProcessFacade facade;
    private final CatalogService catalog;

    public OrderController(OrderProcessFacade facade, CatalogService catalog) {
        this.facade = facade;
        this.catalog = catalog;
    }

    public OrderBuilder newOrder() {
        return OrderBuilder.forCatalog(catalog);
    }

    public Order receive(Employee actor, OrderBuilder builder) {
        Order o = facade.receiveOrder(actor, builder);
        ConsoleView.ok("Tạo đơn " + o.id() + " (" + o.method().label() + ")");
        for (OrderLine l : o.lines()) {
            ConsoleView.line(String.format("- %s: %s %s x %s = %s", l.serviceName(), trim(l.quantity()),
                l.unit().label(), Money.format(l.unitPrice()), Money.format(l.amount())));
        }
        ConsoleView.line("Tổng tiền: " + Money.format(o.total()));
        return o;
    }

    public void advance(Employee actor, String orderId) {
        StatusChange c = facade.advance(actor, orderId);
        ConsoleView.ok(String.format("Đơn %s: %s -> %s", orderId, c.from().label(), c.to().label()));
    }

    public Payment pay(Employee actor, String orderId, PaymentMethod method) {
        Payment p = facade.pay(actor, orderId, method);
        ConsoleView.line(String.format("Thanh toán %s bằng %s: %s (%s)", orderId, method.label(),
            p.status().label(), p.message()));
        return p;
    }

    public void assignCourier(Employee actor, String orderId, String courierId) {
        Delivery d = facade.assignCourier(actor, orderId, courierId);
        ConsoleView.ok("Đơn " + orderId + " được phân công cho " + d.courierId() + " (" + d.status().label() + ")");
    }

    public void pickUp(Employee courier, String orderId) {
        Delivery d = facade.pickUp(courier, orderId);
        ConsoleView.ok("Đơn " + orderId + ": " + d.status().label() + " tại " + d.pickupAddress());
        printTrack(d);
    }

    public void deliver(Employee courier, String orderId) {
        Delivery d = facade.deliver(courier, orderId);
        ConsoleView.ok("Đơn " + orderId + ": " + d.status().label() + " tại " + d.returnAddress());
    }

    public void printSummary(String orderId) {
        OrderSummary s = facade.summary(orderId);
        ConsoleView.line(String.format("Đơn %s | %s | %s | %s | Xử lý: %s | Thanh toán: %s",
            s.orderId(), s.customerName(), s.branchName(), Money.format(s.total()),
            s.processing().label(), s.payment().label()));
    }

    private void printTrack(Delivery d) {
        int i = 1;
        for (GpsPoint p : d.track()) {
            ConsoleView.line(String.format("GPS #%d: (%.5f, %.5f)", i++, p.latitude(), p.longitude()));
        }
    }

    private static String trim(double v) {
        return v == Math.floor(v) ? String.valueOf((long) v) : String.valueOf(v);
    }
}
