package com.laundry.business.delivery;

import com.laundry.business.order.Order;
import com.laundry.business.order.OrderApi;
import com.laundry.business.order.ReceiveMethod;
import com.laundry.business.staff.AccessLevel;
import com.laundry.business.staff.AuthorizationService;
import com.laundry.business.staff.Employee;
import com.laundry.business.staff.ModuleId;
import com.laundry.business.staff.Role;
import com.laundry.business.staff.StaffApi;
import com.laundry.common.AccessDeniedException;
import com.laundry.common.BusinessException;
import com.laundry.common.SystemConfig;
import java.util.List;

/** Module M05: giao nhận và theo dõi vị trí GPS (mô phỏng). Phụ thuộc M03, M08. */
public class DeliveryService {
    private final DeliveryRepository repo;
    private final AuthorizationService auth;
    private final OrderApi orders;
    private final StaffApi staff;
    private final GpsProvider gps;

    public DeliveryService(DeliveryRepository repo, AuthorizationService auth, OrderApi orders,
                           StaffApi staff, GpsProvider gps) {
        this.repo = repo;
        this.auth = auth;
        this.orders = orders;
        this.staff = staff;
        this.gps = gps;
    }

    /** QĐ01, QĐ02: chỉ đơn lấy đồ tận nơi mới có hồ sơ giao nhận và bắt buộc có đủ hai địa chỉ. */
    public Delivery create(Order order) {
        if (order.method() != ReceiveMethod.HOME_PICKUP) {
            throw new BusinessException("Đơn khách tự mang đến cửa hàng không có giao nhận (QĐ01).");
        }
        return repo.save(new Delivery(order.id(), order.branchId(), order.pickupAddress(), order.returnAddress()));
    }

    public Delivery assign(Employee actor, String orderId, String courierId) {
        auth.require(actor, ModuleId.M05, AccessLevel.MANAGE);
        Employee courier = staff.get(courierId);
        if (courier.role() != Role.COURIER) {
            throw new BusinessException("Nhân viên " + courierId + " không phải nhân viên giao nhận.");
        }
        Delivery d = find(orderId);
        d.assign(courierId);
        return repo.save(d);
    }

    public Delivery markPickedUp(Employee courier, String orderId) {
        Delivery d = checkCourier(courier, orderId, DeliveryStatus.ASSIGNED);
        int steps = SystemConfig.getInstance().getGpsSteps();
        d.markPickedUp(gps.simulateRoute("CN:" + d.branchId(), d.pickupAddress(), steps));
        return repo.save(d);
    }

    public Delivery markDelivered(Employee courier, String orderId) {
        Delivery d = checkCourier(courier, orderId, DeliveryStatus.PICKED_UP);
        int steps = SystemConfig.getInstance().getGpsSteps();
        d.markDelivered(gps.simulateRoute("CN:" + d.branchId(), d.returnAddress(), steps));
        return repo.save(d);
    }

    public List<GpsPoint> track(String orderId) {
        return find(orderId).track();
    }

    public Delivery find(String orderId) {
        return repo.findByOrderId(orderId)
            .orElseThrow(() -> new BusinessException("Đơn hàng " + orderId + " không có hồ sơ giao nhận."));
    }

    private Delivery checkCourier(Employee courier, String orderId, DeliveryStatus expected) {
        auth.require(courier, ModuleId.M05, AccessLevel.MANAGE);
        Delivery d = find(orderId);
        if (!courier.id().equals(d.courierId())) {
            throw new AccessDeniedException("Nhân viên " + courier.id() + " không được phân công giao đơn " + orderId + ".");
        }
        if (d.status() != expected) {
            throw new BusinessException("Trạng thái giao nhận hiện tại là \"" + d.status().label() + "\", không thể thực hiện bước này.");
        }
        return d;
    }
}
