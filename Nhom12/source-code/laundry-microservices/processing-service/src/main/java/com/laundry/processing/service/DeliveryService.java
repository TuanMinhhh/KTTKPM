package com.laundry.processing.service;

import com.laundry.common.AccessDeniedException;
import com.laundry.common.BusinessException;
import com.laundry.common.NotFoundException;
import com.laundry.common.SystemConfig;
import com.laundry.common.security.AccessLevel;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.ModuleId;
import com.laundry.common.security.Role;
import com.laundry.processing.client.StaffClient;
import com.laundry.processing.domain.Delivery;
import com.laundry.processing.domain.DeliveryStatus;
import com.laundry.processing.domain.GpsPoint;
import com.laundry.processing.domain.GpsProvider;
import com.laundry.processing.repository.DeliveryRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * M05: giao đồ tận nhà và theo dõi vị trí GPS (mô phỏng).
 * Phân công nhân viên giao nhận ở đây; hai bước "Đang giao" và "Hoàn tất" do ProcessingService chuyển
 * (cùng một mẫu State với các bước giặt, ủi) rồi gọi sang đây để cập nhật hồ sơ giao và GPS.
 */
@Service
public class DeliveryService {
    private final DeliveryRepository repo;
    private final AuthorizationService auth;
    private final StaffClient staff;
    private final GpsProvider gps;

    public DeliveryService(DeliveryRepository repo, AuthorizationService auth, StaffClient staff, GpsProvider gps) {
        this.repo = repo;
        this.auth = auth;
        this.staff = staff;
        this.gps = gps;
    }

    /** QĐ02: đơn giao tận nhà phải có địa chỉ giao đồ. */
    public Delivery create(String orderId, String branchId, String address) {
        if (address == null || address.isBlank()) {
            throw new BusinessException("Đơn giao tận nhà phải có địa chỉ giao đồ (QĐ02).");
        }
        return repo.save(new Delivery(orderId, branchId, address.trim()));
    }

    /**
     * Phân công (hoặc đổi) nhân viên giao: hỏi staff-service để chắc chắn người được giao là nhân viên giao nhận.
     * NV giao nhận có quyền thao tác M05 để giao đơn của mình, nhưng việc phân công chỉ dành cho
     * NV tiếp nhận và quản trị viên (UC08).
     */
    public synchronized Delivery assign(CurrentUser actor, String orderId, String courierId) {
        auth.require(actor, ModuleId.M05, AccessLevel.MANAGE);
        if (actor.role() != Role.RECEPTION && actor.role() != Role.ADMIN) {
            throw new AccessDeniedException("Chỉ nhân viên tiếp nhận hoặc quản trị viên được phân công giao hàng.");
        }
        if (courierId == null || courierId.isBlank()) {
            throw new BusinessException("Hãy chọn nhân viên giao nhận.");
        }
        Delivery d = find(orderId);
        if (d.status() != DeliveryStatus.PENDING && d.status() != DeliveryStatus.ASSIGNED) {
            throw new BusinessException("Đơn " + orderId + " đã bắt đầu giao, không thể phân công lại.");
        }
        StaffClient.Employee courier = staff.get(courierId);
        if (!"COURIER".equals(courier.role())) {
            throw new BusinessException("Nhân viên " + courierId + " không phải nhân viên giao nhận.");
        }
        d.assign(courierId);
        return repo.save(d);
    }

    // ----- Gọi từ ProcessingService khi chuyển trạng thái đơn giao tận nhà -----

    /** Chỉ nhân viên được phân công mới được bắt đầu giao / xác nhận đã giao. */
    void checkAssignedCourier(CurrentUser actor, String orderId) {
        Delivery d = find(orderId);
        if (d.courierId() == null) {
            throw new BusinessException("Đơn " + orderId + " chưa được phân công nhân viên giao nhận.");
        }
        if (!d.courierId().equals(actor.id())) {
            throw new AccessDeniedException("Đơn " + orderId + " được phân công cho nhân viên " + d.courierId()
                + ", không phải " + actor.id() + ".");
        }
    }

    Delivery startDelivering(String orderId) {
        Delivery d = find(orderId);
        int steps = SystemConfig.getInstance().getGpsSteps();
        d.startDelivering(gps.simulateRoute("CN:" + d.branchId(), d.address(), steps));
        return repo.save(d);
    }

    Delivery markDelivered(String orderId) {
        Delivery d = find(orderId);
        d.markDelivered();
        return repo.save(d);
    }

    // ----- Tra cứu cho người dùng (cần quyền xem M05) -----
    public List<Delivery> all(CurrentUser actor) {
        auth.require(actor, ModuleId.M05, AccessLevel.VIEW);
        return repo.findAll();
    }

    public Delivery find(CurrentUser actor, String orderId) {
        auth.require(actor, ModuleId.M05, AccessLevel.VIEW);
        return find(orderId);
    }

    public List<GpsPoint> track(CurrentUser actor, String orderId) {
        return find(actor, orderId).track();
    }

    // ----- Dùng nội bộ -----
    public Delivery find(String orderId) {
        return repo.findByOrderId(orderId)
            .orElseThrow(() -> new NotFoundException("Đơn hàng " + orderId + " không giao tận nhà."));
    }

    public Optional<Delivery> findOptional(String orderId) {
        return repo.findByOrderId(orderId);
    }
}
