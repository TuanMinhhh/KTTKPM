package com.laundry.business.payment;

import com.laundry.business.order.Order;
import com.laundry.business.order.OrderApi;
import com.laundry.business.staff.AccessLevel;
import com.laundry.business.staff.AuthorizationService;
import com.laundry.business.staff.Employee;
import com.laundry.business.staff.ModuleId;
import com.laundry.common.BusinessException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Module M06: thanh toán. Trạng thái thanh toán độc lập với trạng thái xử lý (QĐ07). */
public class PaymentService implements PaymentApi {
    private final PaymentRepository repo;
    private final AuthorizationService auth;
    private final OrderApi orders;
    private final Map<PaymentMethod, PaymentCreator> creators = new EnumMap<>(PaymentMethod.class);

    public PaymentService(PaymentRepository repo, AuthorizationService auth, OrderApi orders, PaymentGateway gateway) {
        this.repo = repo;
        this.auth = auth;
        this.orders = orders;
        creators.put(PaymentMethod.CASH, new PaymentCreators.Cash());
        creators.put(PaymentMethod.BANK_TRANSFER, new PaymentCreators.BankTransfer());
        creators.put(PaymentMethod.ONLINE, new PaymentCreators.Online(gateway));
    }

    public Payment pay(Employee actor, String orderId, PaymentMethod method) {
        auth.require(actor, ModuleId.M06, AccessLevel.MANAGE);
        Order order = orders.get(orderId);
        if (statusOf(orderId) == PaymentStatus.PAID) {
            throw new BusinessException("Đơn hàng " + orderId + " đã được thanh toán.");
        }
        return repo.save(creators.get(method).pay(orderId, order.total()));
    }

    @Override
    public PaymentStatus statusOf(String orderId) {
        boolean paid = repo.findByOrderId(orderId).stream().anyMatch(p -> p.status() == PaymentStatus.PAID);
        return paid ? PaymentStatus.PAID : PaymentStatus.UNPAID;
    }

    @Override
    public long paidAmount(String orderId) {
        return repo.findByOrderId(orderId).stream()
            .filter(p -> p.status() == PaymentStatus.PAID).mapToLong(Payment::amount).sum();
    }

    public List<Payment> history(String orderId) {
        return repo.findByOrderId(orderId);
    }
}
