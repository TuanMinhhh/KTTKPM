package com.laundry.business.processing;

import com.laundry.business.order.Order;
import com.laundry.business.catalog.ServiceType;
import com.laundry.business.staff.AccessLevel;
import com.laundry.business.staff.AuthorizationService;
import com.laundry.business.staff.Employee;
import com.laundry.business.staff.ModuleId;
import com.laundry.common.BusinessException;
import java.time.LocalDateTime;
import java.util.List;

/** Module M04: quản lý trạng thái xử lý đơn hàng (QĐ07: độc lập với trạng thái thanh toán). */
public class ProcessingService {
    private final ProcessingRepository repo;
    private final AuthorizationService auth;
    private final OrderStatusPublisher publisher;

    public ProcessingService(ProcessingRepository repo, AuthorizationService auth, OrderStatusPublisher publisher) {
        this.repo = repo;
        this.auth = auth;
        this.publisher = publisher;
    }

    /** Khởi tạo hồ sơ xử lý ở trạng thái "Đã tiếp nhận" ngay sau khi đơn được tạo. */
    public OrderProcessing start(Employee actor, Order order) {
        OrderProcessing p = new OrderProcessing(order.id(), order.customerId(),
            order.hasType(ServiceType.IRON), actor.id());
        repo.save(p);
        publisher.publish(new OrderStatusEvent(order.id(), order.customerId(), null, StatusCode.RECEIVED, LocalDateTime.now()));
        return p;
    }

    public StatusChange advance(Employee actor, String orderId) {
        auth.require(actor, ModuleId.M04, AccessLevel.MANAGE);
        OrderProcessing p = find(orderId);
        StatusChange change = p.advance(actor.id());
        repo.save(p);
        publisher.publish(new OrderStatusEvent(orderId, p.customerId(), change.from(), change.to(), change.time()));
        return change;
    }

    public StatusCode statusOf(String orderId) {
        return find(orderId).status();
    }

    public List<StatusChange> history(String orderId) {
        return find(orderId).history();
    }

    public List<String> orderIdsByStatus(StatusCode status) {
        return repo.findAll().stream().filter(p -> p.status() == status).map(OrderProcessing::orderId).toList();
    }

    private OrderProcessing find(String orderId) {
        return repo.findByOrderId(orderId)
            .orElseThrow(() -> new BusinessException("Đơn hàng " + orderId + " chưa có hồ sơ xử lý."));
    }
}
