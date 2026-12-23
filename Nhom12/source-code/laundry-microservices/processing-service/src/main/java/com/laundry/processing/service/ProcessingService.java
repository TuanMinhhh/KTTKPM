package com.laundry.processing.service;

import com.laundry.common.BusinessException;
import com.laundry.common.NotFoundException;
import com.laundry.common.security.AccessLevel;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.ModuleId;
import com.laundry.processing.domain.Delivery;
import com.laundry.processing.domain.DeliveryStatus;
import com.laundry.processing.domain.OrderProcessing;
import com.laundry.processing.domain.OrderStatusEvent;
import com.laundry.processing.domain.OrderStatusPublisher;
import com.laundry.processing.domain.StatusChange;
import com.laundry.processing.domain.StatusCode;
import com.laundry.processing.repository.ProcessingRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** M04: quản lý trạng thái xử lý đơn hàng (QĐ07: độc lập với trạng thái thanh toán ở payment-service). */
@Service
public class ProcessingService {
    private final ProcessingRepository repo;
    private final AuthorizationService auth;
    private final OrderStatusPublisher publisher;
    private final DeliveryService deliveries;

    public ProcessingService(ProcessingRepository repo, AuthorizationService auth,
                             OrderStatusPublisher publisher, DeliveryService deliveries) {
        this.repo = repo;
        this.auth = auth;
        this.publisher = publisher;
        this.deliveries = deliveries;
    }

    /** Dữ liệu order-service gửi sang khi đơn vừa được tạo. */
    public record StartRequest(String orderId, String customerId, String customerPhone, String branchId,
                               boolean requiresIroning, String receiveMethod, String pickupAddress, String returnAddress) {}

    /**
     * API nội bộ (Gateway chặn khi gọi từ bên ngoài): khởi tạo hồ sơ xử lý ở trạng thái "Đã tiếp nhận",
     * tạo hồ sơ giao nhận nếu đơn lấy đồ tận nơi (QĐ01, QĐ02), rồi báo cho Observer (gửi thông báo).
     */
    public synchronized OrderProcessing start(CurrentUser actor, StartRequest req) {
        auth.require(actor, ModuleId.M03, AccessLevel.MANAGE);   // chỉ người có quyền tạo đơn
        if (req.orderId() == null || !req.orderId().matches("DH\\d{3,}")) {
            throw new BusinessException("Mã đơn hàng không hợp lệ.");
        }
        if (req.customerId() == null || req.customerPhone() == null || req.branchId() == null) {
            throw new BusinessException("Thiếu thông tin khách hàng hoặc chi nhánh.");
        }
        if (repo.findByOrderId(req.orderId()).isPresent()) {
            throw new BusinessException("Đơn hàng " + req.orderId() + " đã có hồ sơ xử lý.");
        }
        OrderProcessing p = new OrderProcessing(req.orderId(), req.customerId(), req.customerPhone(),
            req.branchId(), req.requiresIroning(), actor.id());
        if ("HOME_PICKUP".equals(req.receiveMethod())) {
            // tạo trước khi lưu hồ sơ xử lý: nếu thiếu địa chỉ thì không để lại hồ sơ dở dang
            deliveries.create(req.orderId(), req.branchId(), req.pickupAddress(), req.returnAddress());
        }
        repo.save(p);
        publisher.publish(new OrderStatusEvent(p.orderId(), p.customerId(), p.customerPhone(),
            null, StatusCode.RECEIVED, LocalDateTime.now()));
        return p;
    }

    /**
     * Chuyển đơn sang trạng thái kế tiếp (State) rồi phát sự kiện cho các Observer.
     * synchronized: đọc – đổi trạng thái – ghi lại CSDL phải liền một mạch, tránh hai người bấm cùng lúc
     * cùng đọc trạng thái cũ và làm mất một lần chuyển.
     */
    public synchronized StatusChange advance(CurrentUser actor, String orderId) {
        auth.require(actor, ModuleId.M04, AccessLevel.MANAGE);
        OrderProcessing p = find(orderId);
        checkDelivery(p);
        StatusChange change = p.advance(actor.id());
        repo.save(p);
        publisher.publish(new OrderStatusEvent(orderId, p.customerId(), p.customerPhone(),
            change.from(), change.to(), change.time()));
        return change;
    }

    /**
     * Đơn lấy đồ tận nơi: phải lấy đồ xong mới bắt đầu giặt, và phải trả đồ xong mới được hoàn tất.
     * (Xử lý và giao nhận cùng nằm trong processing-service nên kiểm tra được trực tiếp.)
     */
    private void checkDelivery(OrderProcessing p) {
        Optional<Delivery> d = deliveries.findOptional(p.orderId());
        if (d.isEmpty()) {
            return;
        }
        DeliveryStatus ds = d.get().status();
        if (p.status() == StatusCode.RECEIVED && ds != DeliveryStatus.PICKED_UP && ds != DeliveryStatus.DELIVERED) {
            throw new BusinessException("Đơn lấy tận nơi: nhân viên giao nhận chưa lấy đồ, chưa thể bắt đầu giặt.");
        }
        if (p.status() == StatusCode.READY && ds != DeliveryStatus.DELIVERED) {
            throw new BusinessException("Đơn lấy tận nơi: chưa trả đồ cho khách, chưa thể hoàn tất.");
        }
    }

    public StatusCode statusOf(String orderId) {
        return find(orderId).status();
    }

    public List<StatusChange> history(String orderId) {
        return find(orderId).history();
    }

    // ----- Tra cứu cho người dùng (cần quyền xem M04) -----
    public List<OrderProcessing> all(CurrentUser actor) {
        auth.require(actor, ModuleId.M04, AccessLevel.VIEW);
        return repo.findAll();
    }

    public OrderProcessing find(CurrentUser actor, String orderId) {
        auth.require(actor, ModuleId.M04, AccessLevel.VIEW);
        return find(orderId);
    }

    public int failedNotifications(CurrentUser actor) {
        auth.require(actor, ModuleId.M04, AccessLevel.VIEW);
        return publisher.failedDeliveries();
    }

    public int failedNotifications() {
        return publisher.failedDeliveries();
    }

    public OrderProcessing find(String orderId) {
        return repo.findByOrderId(orderId)
            .orElseThrow(() -> new NotFoundException("Đơn hàng " + orderId + " chưa có hồ sơ xử lý."));
    }
}
