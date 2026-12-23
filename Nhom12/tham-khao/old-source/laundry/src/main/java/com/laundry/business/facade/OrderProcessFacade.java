package com.laundry.business.facade;

import com.laundry.business.branch.BranchApi;
import com.laundry.business.customer.CustomerApi;
import com.laundry.business.delivery.Delivery;
import com.laundry.business.delivery.DeliveryService;
import com.laundry.business.order.Order;
import com.laundry.business.order.OrderBuilder;
import com.laundry.business.order.OrderService;
import com.laundry.business.order.ReceiveMethod;
import com.laundry.business.payment.Payment;
import com.laundry.business.payment.PaymentMethod;
import com.laundry.business.payment.PaymentService;
import com.laundry.business.processing.ProcessingService;
import com.laundry.business.processing.StatusChange;
import com.laundry.business.staff.Employee;
import java.util.List;

/**
 * Mẫu Facade: một điểm vào đơn giản cho quy trình đơn hàng, che giấu việc phối hợp
 * các module M03, M04, M05, M06 (và M07 gián tiếp qua sự kiện).
 */
public class OrderProcessFacade {
    private final OrderService orders;
    private final CustomerApi customers;
    private final BranchApi branches;
    private final ProcessingService processing;
    private final DeliveryService delivery;
    private final PaymentService payments;

    public OrderProcessFacade(OrderService orders, CustomerApi customers, BranchApi branches,
                              ProcessingService processing, DeliveryService delivery, PaymentService payments) {
        this.orders = orders;
        this.customers = customers;
        this.branches = branches;
        this.processing = processing;
        this.delivery = delivery;
        this.payments = payments;
    }

    /** Tạo đơn, khởi tạo hồ sơ xử lý (kéo theo thông báo) và hồ sơ giao nhận nếu lấy đồ tận nơi. */
    public Order receiveOrder(Employee actor, OrderBuilder builder) {
        Order order = orders.create(actor, builder);
        processing.start(actor, order);
        if (order.method() == ReceiveMethod.HOME_PICKUP) {
            delivery.create(order);
        }
        return order;
    }

    public StatusChange advance(Employee actor, String orderId) {
        return processing.advance(actor, orderId);
    }

    public Payment pay(Employee actor, String orderId, PaymentMethod method) {
        return payments.pay(actor, orderId, method);
    }

    public Delivery assignCourier(Employee actor, String orderId, String courierId) {
        return delivery.assign(actor, orderId, courierId);
    }

    public Delivery pickUp(Employee courier, String orderId) {
        return delivery.markPickedUp(courier, orderId);
    }

    public Delivery deliver(Employee courier, String orderId) {
        return delivery.markDelivered(courier, orderId);
    }

    public OrderSummary summary(String orderId) {
        Order o = orders.get(orderId);
        return new OrderSummary(o.id(), customers.get(o.customerId()).name(), branches.get(o.branchId()).name(),
            o.method(), o.total(), processing.statusOf(orderId), payments.statusOf(orderId));
    }

    public List<Order> customerHistory(String customerId) {
        return orders.byCustomer(customerId);
    }
}
