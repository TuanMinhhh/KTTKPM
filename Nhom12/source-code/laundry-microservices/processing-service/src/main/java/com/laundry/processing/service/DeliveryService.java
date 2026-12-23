package com.laundry.processing.service;

import com.laundry.common.AccessDeniedException;
import com.laundry.common.BusinessException;
import com.laundry.common.NotFoundException;
import com.laundry.common.SystemConfig;
import com.laundry.common.security.AccessLevel;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.ModuleId;
import com.laundry.processing.client.StaffClient;
import com.laundry.processing.domain.Delivery;
import com.laundry.processing.domain.DeliveryStatus;
import com.laundry.processing.domain.GpsPoint;
import com.laundry.processing.domain.GpsProvider;
import com.laundry.processing.domain.StatusCode;
import com.laundry.processing.repository.DeliveryRepository;
import com.laundry.processing.repository.ProcessingRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** M05: giao nhận tận nơi và theo dõi vị trí GPS (mô phỏng). */
@Service
public class DeliveryService {
    private final DeliveryRepository repo;
    private final ProcessingRepository processing;
    private final AuthorizationService auth;
    private final StaffClient staff;
    private final GpsProvider gps;

    public DeliveryService(DeliveryRepository repo, ProcessingRepository processing, AuthorizationService auth,
                           StaffClient staff, GpsProvider gps) {
        this.repo = repo;
        this.processing = processing;
        this.auth = auth;
        this.staff = staff;
        this.gps = gps;
    }

    /** QĐ02: hồ sơ giao nhận phải có đủ địa chỉ lấy đồ và trả đồ. */
    public Delivery create(String orderId, String branchId, String pickupAddress, String returnAddress) {
        if (pickupAddress == null || pickupAddress.isBlank() || returnAddress == null || returnAddress.isBlank()) {
            throw new BusinessException("Đơn lấy đồ tận nơi phải có địa chỉ lấy đồ và địa chỉ trả đồ (QĐ02).");
        }
        return repo.save(new Delivery(orderId, branchId, pickupAddress, returnAddress));
    }

    /** Phân công: hỏi staff-service để chắc chắn người được giao là nhân viên giao nhận. */
    public synchronized Delivery assign(CurrentUser actor, String orderId, String courierId) {
        auth.require(actor, ModuleId.M05, AccessLevel.MANAGE);
        if (courierId == null || courierId.isBlank()) {
            throw new BusinessException("Hãy chọn nhân viên giao nhận.");
        }
        Delivery d = find(orderId);
        if (d.status() != DeliveryStatus.PENDING && d.status() != DeliveryStatus.ASSIGNED) {
            throw new BusinessException("Đơn " + orderId + " đã được lấy đồ, không thể phân công lại.");
        }
        StaffClient.Employee courier = staff.get(courierId);
        if (!"COURIER".equals(courier.role())) {
            throw new BusinessException("Nhân viên " + courierId + " không phải nhân viên giao nhận.");
        }
        d.assign(courierId);
        return repo.save(d);
    }

    public synchronized Delivery markPickedUp(CurrentUser courier, String orderId) {
        Delivery d = checkCourier(courier, orderId, DeliveryStatus.ASSIGNED);
        int steps = SystemConfig.getInstance().getGpsSteps();
        d.markPickedUp(gps.simulateRoute("CN:" + d.branchId(), d.pickupAddress(), steps));
        return repo.save(d);
    }

    /** Chỉ trả đồ khi đơn đã giặt xong (trạng thái xử lý "Sẵn sàng giao"). */
    public synchronized Delivery markDelivered(CurrentUser courier, String orderId) {
        Delivery d = checkCourier(courier, orderId, DeliveryStatus.PICKED_UP);
        boolean ready = processing.findByOrderId(orderId).map(p -> p.status() == StatusCode.READY).orElse(false);
        if (!ready) {
            throw new BusinessException("Đơn " + orderId + " chưa ở trạng thái \"Sẵn sàng giao\", chưa thể trả đồ.");
        }
        int steps = SystemConfig.getInstance().getGpsSteps();
        d.markDelivered(gps.simulateRoute("CN:" + d.branchId(), d.returnAddress(), steps));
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
            .orElseThrow(() -> new NotFoundException("Đơn hàng " + orderId + " không có hồ sơ giao nhận."));
    }

    public Optional<Delivery> findOptional(String orderId) {
        return repo.findByOrderId(orderId);
    }

    private Delivery checkCourier(CurrentUser courier, String orderId, DeliveryStatus expected) {
        auth.require(courier, ModuleId.M05, AccessLevel.MANAGE);
        Delivery d = find(orderId);
        if (!courier.id().equals(d.courierId())) {
            throw new AccessDeniedException("Nhân viên " + courier.id() + " không được phân công giao đơn " + orderId + ".");
        }
        if (d.status() != expected) {
            throw new BusinessException("Trạng thái giao nhận hiện tại là \"" + d.status().label()
                + "\", không thể thực hiện bước này.");
        }
        return d;
    }
}
