package com.laundry.processing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.laundry.common.AccessDeniedException;
import com.laundry.common.BusinessException;
import com.laundry.common.NotFoundException;
import com.laundry.common.db.Db;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.Role;
import com.laundry.processing.client.StaffClient;
import com.laundry.processing.domain.DeliveryStatus;
import com.laundry.processing.domain.OrderStatusEvent;
import com.laundry.processing.domain.OrderStatusPublisher;
import com.laundry.processing.domain.StatusCode;
import com.laundry.processing.integration.SimulatedGpsProvider;
import com.laundry.processing.repository.DeliveryRepository;
import com.laundry.processing.repository.ProcessingRepository;
import com.laundry.processing.service.DeliveryService;
import com.laundry.processing.service.ProcessingService;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProcessingServiceTest {
    private final CurrentUser reception = CurrentUser.of("NV002", Role.RECEPTION);
    private final CurrentUser processor = CurrentUser.of("NV003", Role.PROCESSOR);
    private final CurrentUser courier = CurrentUser.of("NV004", Role.COURIER);

    /** Giả lập staff-service. */
    private final StaffClient staff = id -> {
        Map<String, String> roles = Map.of("NV002", "RECEPTION", "NV003", "PROCESSOR", "NV004", "COURIER", "NV006", "COURIER");
        if (!roles.containsKey(id)) {
            throw new NotFoundException("Không tìm thấy nhân viên " + id);
        }
        return new StaffClient.Employee(id, "NV " + id, roles.get(id), "CN001");
    };

    private OrderStatusPublisher publisher;
    private final List<OrderStatusEvent> received = new ArrayList<>();
    private ProcessingService processing;
    private DeliveryService deliveries;

    @BeforeEach
    void setUp() {
        AuthorizationService auth = new AuthorizationService();
        publisher = new OrderStatusPublisher();
        publisher.subscribe(received::add);   // Observer ghi lại sự kiện để kiểm tra
        Db db = Db.memory();   // CSDL SQLite trong bộ nhớ, sạch cho mỗi test
        ProcessingRepository processingRepo = new ProcessingRepository(db);
        deliveries = new DeliveryService(new DeliveryRepository(db), auth, staff, new SimulatedGpsProvider());
        processing = new ProcessingService(processingRepo, auth, publisher, deliveries);
    }

    private void start(String orderId, boolean ironing) {
        processing.start(reception, new ProcessingService.StartRequest(orderId, "KH001", "0901234567", "CN001",
            ironing, false, null));
    }

    private void startHomeDelivery(String orderId) {
        processing.start(reception, new ProcessingService.StartRequest(orderId, "KH001", "0901234567", "CN001",
            false, true, "12 Cầu Giấy"));
    }

    @Test
    @DisplayName("TC12 - State: đơn có là ủi, khách tự đến lấy: NV xử lý qua 3 bước, NV tiếp nhận hoàn tất; lịch sử đủ 5 lần")
    void tc12_fullLifecycle() {
        start("DH001", true);
        assertEquals(List.of(StatusCode.RECEIVED, StatusCode.WASHING, StatusCode.IRONING, StatusCode.READY,
            StatusCode.COMPLETED), processing.find("DH001").plannedSteps());
        List<StatusCode> seen = new ArrayList<>(List.of(processing.statusOf("DH001")));
        for (int i = 0; i < 3; i++) {
            seen.add(processing.advance(processor, "DH001").to());
        }
        seen.add(processing.advance(reception, "DH001").to());
        assertEquals(processing.find("DH001").plannedSteps(), seen);
        assertEquals(5, processing.history("DH001").size());
    }

    @Test
    @DisplayName("TC13 - State: đơn chỉ giặt bỏ qua bước Đang ủi (Đang giặt → Sẵn sàng giao)")
    void tc13_skipIroning() {
        start("DH001", false);
        processing.advance(processor, "DH001");
        processing.advance(processor, "DH001");
        assertEquals(StatusCode.READY, processing.statusOf("DH001"));
        assertEquals(List.of(StatusCode.RECEIVED, StatusCode.WASHING, StatusCode.READY, StatusCode.COMPLETED),
            processing.find("DH001").plannedSteps());
    }

    @Test
    @DisplayName("TC14 - State: chuyển trạng thái khi đơn đã hoàn tất bị từ chối")
    void tc14_completed() {
        start("DH001", false);
        processing.advance(processor, "DH001");
        processing.advance(processor, "DH001");
        processing.advance(reception, "DH001");
        assertEquals(StatusCode.COMPLETED, processing.statusOf("DH001"));
        assertThrows(BusinessException.class, () -> processing.advance(reception, "DH001"));
    }

    @Test
    @DisplayName("TC15 (phía phát) - Observer: tạo đơn + 3 lần chuyển trạng thái → 4 sự kiện được phát")
    void tc15_publisherSendsEvents() {
        start("DH001", true);
        for (int i = 0; i < 3; i++) {
            processing.advance(processor, "DH001");
        }
        assertEquals(4, received.size());
        assertEquals("0901234567", received.get(0).customerPhone());
    }

    @Test
    @DisplayName("TC16 - Observer: một bên nhận bị lỗi (ví dụ notification-service tắt) → đơn vẫn chuyển trạng thái")
    void tc16_listenerFailureIsolated() {
        start("DH001", true);
        publisher.subscribe(e -> {
            throw new RuntimeException("notification-service không phản hồi");
        });
        processing.advance(processor, "DH001");
        assertEquals(StatusCode.WASHING, processing.statusOf("DH001"));
        assertEquals(1, processing.failedNotifications());
    }

    @Test
    @DisplayName("TC23 - Giao tận nhà: phân công → NV xử lý đến Sẵn sàng giao → NV giao: Đang giao (GPS 6 điểm) → Hoàn tất")
    void tc23_homeDeliveryFlow() {
        startHomeDelivery("DH001");
        assertEquals(List.of(StatusCode.RECEIVED, StatusCode.WASHING, StatusCode.READY, StatusCode.DELIVERING,
            StatusCode.COMPLETED), processing.find("DH001").plannedSteps());
        assertEquals(DeliveryStatus.PENDING, deliveries.find("DH001").status());
        deliveries.assign(reception, "DH001", "NV004");
        assertEquals(DeliveryStatus.ASSIGNED, deliveries.find("DH001").status());

        processing.advance(processor, "DH001");   // Đang giặt
        processing.advance(processor, "DH001");   // Sẵn sàng giao (đơn không có ủi)
        assertEquals(Role.COURIER, processing.find("DH001").nextPerformer());

        assertEquals(StatusCode.DELIVERING, processing.advance(courier, "DH001").to());
        assertEquals(DeliveryStatus.DELIVERING, deliveries.find("DH001").status());
        assertEquals(6, deliveries.find("DH001").track().size());

        assertEquals(StatusCode.COMPLETED, processing.advance(courier, "DH001").to());
        assertEquals(DeliveryStatus.DELIVERED, deliveries.find("DH001").status());
        assertEquals("NV004", processing.history("DH001").get(4).byEmployeeId());
    }

    @Test
    @DisplayName("TC24 - Giao tận nhà: chỉ NV tiếp nhận/quản trị phân công; phân công sai vai trò bị từ chối; chưa phân công thì chưa giao; NV giao khác bị từ chối; đang giao thì không đổi người")
    void tc24_deliveryRules() {
        startHomeDelivery("DH001");
        assertThrows(AccessDeniedException.class, () -> deliveries.assign(courier, "DH001", "NV004"));   // NV giao không tự phân công
        assertThrows(BusinessException.class, () -> deliveries.assign(reception, "DH001", "NV003"));
        processing.advance(processor, "DH001");
        processing.advance(processor, "DH001");                      // Sẵn sàng giao
        assertThrows(BusinessException.class, () -> processing.advance(courier, "DH001"));   // chưa phân công

        deliveries.assign(reception, "DH001", "NV004");
        CurrentUser otherCourier = CurrentUser.of("NV006", Role.COURIER);
        assertThrows(AccessDeniedException.class, () -> processing.advance(otherCourier, "DH001"));
        processing.advance(courier, "DH001");                        // Đang giao
        assertThrows(BusinessException.class, () -> deliveries.assign(reception, "DH001", "NV006"));
    }

    @Test
    @DisplayName("TC37 - Phân quyền theo bước: chỉ NV xử lý giặt/ủi; chỉ NV giao nhận giao tận nhà; chỉ NV tiếp nhận hoàn tất đơn khách tự lấy")
    void tc37_rolePerStep() {
        start("DH001", false);
        assertThrows(AccessDeniedException.class, () -> processing.advance(reception, "DH001"));
        assertThrows(AccessDeniedException.class, () -> processing.advance(courier, "DH001"));
        processing.advance(processor, "DH001");
        processing.advance(processor, "DH001");                      // Sẵn sàng giao, khách tự đến lấy
        assertThrows(AccessDeniedException.class, () -> processing.advance(processor, "DH001"));
        assertThrows(AccessDeniedException.class, () -> processing.advance(courier, "DH001"));
        assertEquals(StatusCode.COMPLETED, processing.advance(reception, "DH001").to());

        startHomeDelivery("DH002");
        deliveries.assign(reception, "DH002", "NV004");
        processing.advance(processor, "DH002");
        processing.advance(processor, "DH002");                      // Sẵn sàng giao, giao tận nhà
        assertThrows(AccessDeniedException.class, () -> processing.advance(processor, "DH002"));
        assertThrows(AccessDeniedException.class, () -> processing.advance(reception, "DH002"));
        assertEquals(StatusCode.READY, processing.statusOf("DH002"));
    }

    @Test
    @DisplayName("Khởi tạo hồ sơ xử lý: NV xử lý không có quyền; mã đơn sai định dạng, giao tận nhà thiếu địa chỉ bị từ chối; NV kho không được xem")
    void startPermissionsAndValidation() {
        assertThrows(AccessDeniedException.class, () -> processing.start(processor,
            new ProcessingService.StartRequest("DH009", "KH001", "0901234567", "CN001", false, false, null)));
        assertThrows(BusinessException.class, () -> processing.start(reception,
            new ProcessingService.StartRequest("<script>", "KH001", "0901234567", "CN001", false, false, null)));
        assertThrows(BusinessException.class, () -> processing.start(reception,
            new ProcessingService.StartRequest("DH008", "KH001", "0901234567", "CN001", false, true, " ")));
        assertThrows(NotFoundException.class, () -> processing.find("DH008"));   // không để lại hồ sơ dở dang
        start("DH001", false);
        assertThrows(AccessDeniedException.class, () -> processing.all(CurrentUser.of("NV005", Role.WAREHOUSE)));
    }

    @Test
    @DisplayName("TC42 - SQLite: khởi động lại processing-service → trạng thái, lịch sử, giao nhận và GPS còn nguyên; đơn chuyển tiếp đúng")
    void tc42_persistAfterRestart(@TempDir Path dir) {
        String file = dir.resolve("processing-service.db").toString();
        AuthorizationService auth = new AuthorizationService();

        // Lần chạy thứ nhất: đơn giao tận nhà (không là ủi) – phân công, giặt xong, bắt đầu giao
        Db first = Db.file(file);
        ProcessingRepository repo1 = new ProcessingRepository(first);
        DeliveryService d1 = new DeliveryService(new DeliveryRepository(first), auth, staff, new SimulatedGpsProvider());
        ProcessingService p1 = new ProcessingService(repo1, auth, publisher, d1);
        p1.start(reception, new ProcessingService.StartRequest("DH001", "KH001", "0901234567", "CN001",
            false, true, "12 Cầu Giấy"));
        d1.assign(reception, "DH001", "NV004");
        p1.advance(processor, "DH001");
        p1.advance(processor, "DH001");
        p1.advance(courier, "DH001");

        // "Khởi động lại": mở lại đúng file đó bằng các đối tượng mới
        Db second = Db.file(file);
        ProcessingRepository repo2 = new ProcessingRepository(second);
        DeliveryService d2 = new DeliveryService(new DeliveryRepository(second), auth, staff, new SimulatedGpsProvider());
        ProcessingService p2 = new ProcessingService(repo2, auth, publisher, d2);

        assertEquals(StatusCode.DELIVERING, p2.statusOf("DH001"));
        assertEquals(4, p2.history("DH001").size());
        assertTrue(p2.find("DH001").homeDelivery());
        assertEquals(DeliveryStatus.DELIVERING, d2.find("DH001").status());
        assertEquals("NV004", d2.find("DH001").courierId());
        assertTrue(!d2.find("DH001").track().isEmpty(), "các điểm GPS phải được lưu lại");
        // State được dựng lại đúng: NV giao được phân công xác nhận đã giao → Hoàn tất
        assertEquals(StatusCode.COMPLETED, p2.advance(courier, "DH001").to());
    }
}
