package com.laundry.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.laundry.common.AccessDeniedException;
import com.laundry.common.BusinessException;
import com.laundry.common.IdGenerator;
import com.laundry.common.RemoteServiceException;
import com.laundry.common.db.Db;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.Role;
import com.laundry.order.domain.Customer;
import com.laundry.order.domain.Order;
import com.laundry.order.domain.OrderBuilder;
import com.laundry.order.domain.ReceiveMethod;
import com.laundry.order.facade.OrderProcessFacade;
import com.laundry.order.repository.CustomerRepository;
import com.laundry.order.repository.OrderRepository;
import com.laundry.order.service.CustomerService;
import com.laundry.order.service.OrderService;
import com.laundry.order.service.ReportService;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OrderServiceTest {
    private final CurrentUser reception = CurrentUser.of("NV002", Role.RECEPTION);
    private final CurrentUser processor = CurrentUser.of("NV003", Role.PROCESSOR);
    private final CurrentUser courier = CurrentUser.of("NV004", Role.COURIER);
    private final CurrentUser admin = CurrentUser.of("NV001", Role.ADMIN);

    private FakeClients.Catalog catalog;
    private FakeClients.Branch branches;
    private FakeClients.Processing processing;
    private FakeClients.Payment payments;
    private CustomerService customers;
    private OrderService orders;
    private OrderProcessFacade facade;
    private ReportService reports;
    private Customer an;
    private Customer binh;

    @BeforeEach
    void setUp() {
        IdGenerator.reset();
        AuthorizationService auth = new AuthorizationService();
        catalog = new FakeClients.Catalog();
        branches = new FakeClients.Branch();
        processing = new FakeClients.Processing();
        payments = new FakeClients.Payment();
        Db db = Db.memory();   // một CSDL SQLite trong bộ nhớ cho cả hai bảng (đơn tham chiếu khách hàng)
        customers = new CustomerService(new CustomerRepository(db), auth);
        orders = new OrderService(new OrderRepository(db), auth, customers, branches, catalog);
        facade = new OrderProcessFacade(orders, customers, branches, processing, payments, auth);
        reports = new ReportService(orders, branches, payments, auth);
        an = customers.create(reception, "Nguyễn Văn An", "0901234567", "12 Cầu Giấy");
        binh = customers.create(reception, "Trần Thị Bình", "0912345678", "45 Xuân Thủy");
    }

    private OrderBuilder builder() {
        return orders.newOrder(reception).customer(an.id()).branch("CN001");
    }

    /** Đơn mẫu: giặt 5 kg + là ủi 3 món = 125.000 + 36.000 = 161.000 đ. */
    private Order storeOrder() {
        return facade.receiveOrder(reception, builder().addLine("DV001", 5).addLine("DV004", 3));
    }

    @Test
    @DisplayName("TC07 - Builder: dựng đơn giặt 5 kg + là ủi 3 món → DH001, 2 dòng, 161.000 đ")
    void tc07_builder() {
        Order o = storeOrder();
        assertEquals("DH001", o.id());
        assertEquals(2, o.lines().size());
        assertEquals(161_000L, o.total());
        assertEquals(1, processing.started.size(), "đơn mới phải được gửi sang processing-service");
    }

    @Test
    @DisplayName("TC08 - Builder: đơn không có dịch vụ nào bị từ chối")
    void tc08_emptyOrder() {
        assertThrows(BusinessException.class, () -> facade.receiveOrder(reception, builder()));
    }

    @Test
    @DisplayName("TC09 - QĐ02: đơn giao tận nhà thiếu địa chỉ bị từ chối; đủ địa chỉ thì tạo được và báo processing-service")
    void tc09_deliveryAddress() {
        assertThrows(BusinessException.class, () -> facade.receiveOrder(reception,
            builder().method(ReceiveMethod.HOME_DELIVERY).deliveryAddress("  ").addLine("DV001", 2)));
        Order o = facade.receiveOrder(reception, builder().method(ReceiveMethod.HOME_DELIVERY)
            .deliveryAddress("12 Cầu Giấy").addLine("DV001", 2));
        assertEquals(ReceiveMethod.HOME_DELIVERY, o.method());
        assertTrue(processing.started.get(0).homeDelivery());
        assertEquals("12 Cầu Giấy", processing.started.get(0).deliveryAddress());
        Order self = facade.receiveOrder(reception, builder().deliveryAddress("bị bỏ qua").addLine("DV001", 1));
        assertEquals(ReceiveMethod.AT_STORE, self.method());
        assertNull(self.deliveryAddress());
    }

    @Test
    @DisplayName("TC10 - QĐ06: catalog tăng giá sau khi tạo đơn → đơn cũ giữ 161.000 đ, đơn mới theo giá 28.000 đ")
    void tc10_priceSnapshot() {
        Order old = storeOrder();
        catalog.changePrice("DV001", 28_000);
        assertEquals(161_000L, orders.get(reception, old.id()).total());
        Order fresh = facade.receiveOrder(reception, builder().addLine("DV001", 1));
        assertEquals(28_000L, fresh.total());
    }

    @Test
    @DisplayName("TC11 - QĐ04: tạo đơn tại chi nhánh đã ngừng hoạt động bị từ chối")
    void tc11_inactiveBranch() {
        branches.deactivate("CN001");
        assertThrows(BusinessException.class, this::storeOrder);
    }

    @Test
    @DisplayName("TC26 (phần đơn hàng) - Phân quyền: NV xử lý tạo đơn, NV giao nhận xem báo cáo đều bị từ chối")
    void tc26_permissions() {
        assertThrows(AccessDeniedException.class, () -> orders.newOrder(processor));
        assertThrows(AccessDeniedException.class, () -> facade.receiveOrder(processor, builder().addLine("DV001", 1)));
        assertThrows(AccessDeniedException.class, () -> reports.byBranch(courier));
    }

    @Test
    @DisplayName("TC27 - Khách hàng: trùng số điện thoại bị từ chối; tìm \"Văn\" ra Nguyễn Văn An")
    void tc27_customers() {
        assertThrows(BusinessException.class, () -> customers.create(reception, "Người khác", "0901234567", "x"));
        assertEquals(1, customers.search(reception, "Văn").size());
    }

    @Test
    @DisplayName("TC29 - QĐ04: báo cáo chi nhánh 1: 2 đơn, 161.000 đ; chi nhánh 2: 1 đơn, 28.000 đ")
    void tc29_branchReport() {
        Order o1 = storeOrder();
        facade.receiveOrder(reception, builder().addLine("DV002", 2));
        facade.pay(reception, o1.id(), "CASH");
        Order o3 = facade.receiveOrder(reception, orders.newOrder(reception).customer(binh.id()).branch("CN002")
            .addLine("DV003", 1).addLine("DV002", 1));
        facade.pay(reception, o3.id(), "CASH");
        List<ReportService.BranchReport> r = reports.byBranch(admin);
        assertEquals(2, r.get(0).orderCount());
        assertEquals(161_000L, r.get(0).revenue());
        assertEquals(1, r.get(1).orderCount());
        assertEquals(28_000L, r.get(1).revenue());
    }

    @Test
    @DisplayName("Phân quyền xem: NV kho không được xem đơn hàng, khách hàng; NV xử lý được xem đơn; phương thức thanh toán sai bị từ chối")
    void viewPermissions() {
        Order o = storeOrder();
        CurrentUser warehouse = CurrentUser.of("NV005", Role.WAREHOUSE);
        assertThrows(AccessDeniedException.class, () -> orders.all(warehouse));
        assertThrows(AccessDeniedException.class, () -> customers.search(warehouse, ""));
        assertEquals(o.id(), orders.get(processor, o.id()).id());
        assertThrows(BusinessException.class, () -> facade.pay(reception, o.id(), "BITCOIN"));
    }

    @Test
    @DisplayName("TC30 - FR03: lịch sử đơn của khách An có 2 đơn, khách Bình chưa có đơn")
    void tc30_customerHistory() {
        storeOrder();
        facade.receiveOrder(reception, builder().addLine("DV002", 1));
        assertEquals(2, facade.customerHistory(reception, an.id()).size());
        assertEquals(0, facade.customerHistory(reception, binh.id()).size());
    }

    @Test
    @DisplayName("TC40 - FR04: lọc đơn theo khách hàng và trạng thái xử lý (trạng thái lấy từ processing-service)")
    void tc40_searchOrders() {
        storeOrder();                                                                   // DH001 – An
        facade.receiveOrder(reception, builder().addLine("DV002", 1));                  // DH002 – An
        facade.receiveOrder(reception, orders.newOrder(reception).customer(binh.id())
            .branch("CN001").addLine("DV001", 2));                                      // DH003 – Bình
        processing.statuses.put("DH002", "WASHING");

        assertEquals(3, facade.search(reception, null, "").size(), "không lọc thì trả mọi đơn");
        assertEquals(List.of("DH001", "DH002"), ids(facade.search(reception, an.id(), null)));
        assertEquals(List.of("DH002"), ids(facade.search(reception, null, "WASHING")));
        assertEquals(List.of("DH001"), ids(facade.search(reception, an.id(), "RECEIVED")));
        assertTrue(facade.search(reception, binh.id(), "WASHING").isEmpty());
        assertThrows(BusinessException.class, () -> facade.search(reception, null, "DANG_GIAT"));
    }

    private static List<String> ids(List<Order> list) {
        return list.stream().map(Order::id).toList();
    }

    @Test
    @DisplayName("TC36 - Facade bù trừ: processing-service lỗi khi tạo đơn → báo lỗi, không để lại đơn mồ côi, mã đơn không bị nhảy")
    void tc36_compensation() {
        processing.down = true;
        assertThrows(RemoteServiceException.class, this::storeOrder);
        assertTrue(orders.all().isEmpty(), "đơn đã tạo phải được hủy khi processing-service lỗi");
        processing.down = false;
        branches.deactivate("CN002");
        assertThrows(BusinessException.class, () -> facade.receiveOrder(reception,
            orders.newOrder(reception).customer(an.id()).branch("CN002").addLine("DV001", 1)));
        assertEquals("DH002", storeOrder().id(), "đơn thất bại vì kiểm tra nghiệp vụ không được tiêu tốn mã");
    }

    @Test
    @DisplayName("TC41 - SQLite: khởi động lại order-service → khách, đơn và giá đã chụp vẫn còn; mã đơn mới không trùng")
    void tc41_persistAfterRestart(@TempDir Path dir) {
        String file = dir.resolve("order-service.db").toString();
        AuthorizationService auth = new AuthorizationService();

        // Lần chạy thứ nhất: tạo một đơn và lưu vào file
        Db first = Db.file(file);
        CustomerService c1 = new CustomerService(new CustomerRepository(first), auth);
        OrderService o1 = new OrderService(new OrderRepository(first), auth, c1, branches, catalog);
        String kh = c1.create(reception, "Lê Minh Châu", "0987654321", "8 Nguyễn Trãi").id();
        String dh = o1.create(reception, o1.newOrder(reception).customer(kh).branch("CN001")
            .addLine("DV001", 5).addLine("DV004", 3)).id();

        // "Khởi động lại": bộ đếm mã về 0 như JVM mới, mở lại đúng file đó
        IdGenerator.reset();
        Db second = Db.file(file);
        CustomerService c2 = new CustomerService(new CustomerRepository(second), auth);
        OrderService o2 = new OrderService(new OrderRepository(second), auth, c2, branches, catalog);

        Order saved = o2.get(reception, dh);
        assertEquals(161_000L, saved.total());
        assertEquals(2, saved.lines().size());
        assertEquals(25_000L, saved.lines().get(0).unitPrice(), "giá đã chụp lúc tạo đơn (QĐ06) phải còn nguyên");
        assertEquals(List.of("IRON"), saved.lines().get(1).types());
        assertEquals("Lê Minh Châu", c2.get(kh).name());
        String next = o2.create(reception, o2.newOrder(reception).customer(kh).branch("CN001").addLine("DV001", 1)).id();
        assertNotEquals(dh, next, "mã đơn mới không được trùng mã đã lưu");
        assertEquals("DH" + String.format("%03d", Integer.parseInt(dh.substring(2)) + 1), next);
    }
}
