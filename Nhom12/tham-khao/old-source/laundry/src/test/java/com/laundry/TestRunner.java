package com.laundry;

import com.laundry.business.branch.StockItem;
import com.laundry.business.catalog.BasicService;
import com.laundry.business.catalog.ServicePackage;
import com.laundry.business.delivery.Delivery;
import com.laundry.business.delivery.DeliveryStatus;
import com.laundry.business.notification.Notification;
import com.laundry.business.order.Order;
import com.laundry.business.order.OrderBuilder;
import com.laundry.business.order.ReceiveMethod;
import com.laundry.business.payment.Payment;
import com.laundry.business.payment.PaymentMethod;
import com.laundry.business.payment.PaymentStatus;
import com.laundry.business.processing.StatusChange;
import com.laundry.business.processing.StatusCode;
import com.laundry.business.report.BranchReport;
import com.laundry.business.staff.AccessLevel;
import com.laundry.business.staff.AccessPolicy;
import com.laundry.business.staff.Employee;
import com.laundry.business.staff.ModuleId;
import com.laundry.business.staff.Role;
import com.laundry.common.AccessDeniedException;
import com.laundry.common.BusinessException;
import com.laundry.common.SystemConfig;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Bộ kiểm thử tự động không cần thư viện ngoài. Mỗi ca kiểm thử dùng một ứng dụng mới (dữ liệu sạch).
 * Kết quả in ra dạng: MÃ | NHÓM | MÔ TẢ | KẾT QUẢ MONG ĐỢI | PASS/FAIL.
 */
public final class TestRunner {

    interface Body { void run() throws Exception; }

    record Case(String group, String description, String expected, Body body) {}

    static final List<Case> CASES = new ArrayList<>();

    static void test(String group, String description, String expected, Body body) {
        CASES.add(new Case(group, description, expected, body));
    }

    // ----- tiện ích kiểm tra -----
    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    static void eq(Object expected, Object actual) {
        if (!expected.equals(actual)) throw new AssertionError("mong đợi " + expected + " nhưng nhận " + actual);
    }

    static void expect(Class<? extends RuntimeException> type, Runnable r) {
        try {
            r.run();
        } catch (RuntimeException e) {
            if (type.isInstance(e)) return;
            throw new AssertionError("mong đợi " + type.getSimpleName() + " nhưng nhận " + e.getClass().getSimpleName());
        }
        throw new AssertionError("mong đợi " + type.getSimpleName() + " nhưng không có lỗi");
    }

    static final class Fx {
        final Application app = Application.create();
        final DemoData d = new DemoData(app);

        OrderBuilder builder() { return app.orderController.newOrder().customer(d.customerA.id()).branch(d.branch1.id()); }
        Order storeOrder() { return app.facade.receiveOrder(d.reception, builder().addLine(d.wash.id(), 5).addLine(d.ironItem.id(), 3)); }
        void advance(String orderId, int times) { for (int i = 0; i < times; i++) app.facade.advance(d.processor, orderId); }
    }

    static void register() {
        // ---- Mẫu thiết kế khởi tạo ----
        test("Singleton", "Gọi getInstance() nhiều lần và đổi cấu hình qua một tham chiếu",
            "Luôn là cùng một đối tượng, thay đổi thấy được ở mọi tham chiếu", () -> {
                SystemConfig a = SystemConfig.getInstance();
                SystemConfig b = SystemConfig.getInstance();
                check(a == b, "hai tham chiếu khác nhau");
                a.setSmsEnabled(false);
                check(!b.isSmsEnabled(), "thay đổi không thấy ở tham chiếu kia");
                a.resetDefaults();
            });
        test("Composite", "Giá gói Combo = (25.000 + 10.000 + 18.000) giảm 10%",
            "47.700 đ/kg", () -> eq(47_700L, new Fx().d.combo.unitPrice()));
        test("Composite", "Thêm dịch vụ tính theo món vào gói tính theo kg",
            "BusinessException (khác đơn vị tính)", () -> {
                Fx f = new Fx();
                expect(BusinessException.class, () -> f.d.combo.add(f.d.ironItem));
            });
        test("Strategy", "Tính giá 2,5 kg giặt thường theo kg",
            "62.500 đ", () -> eq(62_500L, new Fx().d.wash.priceFor(2.5)));
        test("Strategy", "Tính giá theo món: 3 món hợp lệ, 2,5 món không hợp lệ",
            "36.000 đ; số lượng lẻ bị từ chối", () -> {
                Fx f = new Fx();
                eq(36_000L, f.d.ironItem.priceFor(3));
                expect(BusinessException.class, () -> f.d.ironItem.priceFor(2.5));
            });
        test("Prototype", "Nhân bản gói Combo rồi đổi mức giảm của bản sao lên 15%",
            "Bản sao có 3 dịch vụ, giá 45.050 đ; gói gốc vẫn 47.700 đ", () -> {
                Fx f = new Fx();
                ServicePackage copy = f.app.catalog.copyPackage(f.d.admin, f.d.combo.id(), "Combo Mùa hè", 15);
                eq(3, copy.leafCount());
                eq(45_050L, copy.unitPrice());
                eq(47_700L, f.d.combo.unitPrice());
                check(!copy.id().equals(f.d.combo.id()), "bản sao trùng mã với bản gốc");
            });
        // ---- Builder và quy tắc đơn hàng ----
        test("Builder", "Dựng đơn: giặt 5 kg + là ủi 3 món",
            "Mã DH001, 2 dòng, tổng 161.000 đ", () -> {
                Order o = new Fx().storeOrder();
                eq("DH001", o.id());
                eq(2, o.lines().size());
                eq(161_000L, o.total());
            });
        test("Builder", "Dựng đơn không có dịch vụ nào",
            "BusinessException", () -> {
                Fx f = new Fx();
                expect(BusinessException.class, () -> f.app.facade.receiveOrder(f.d.reception, f.builder()));
            });
        test("QĐ02", "Đơn lấy tận nơi thiếu địa chỉ; sau đó có đủ hai địa chỉ",
            "Thiếu địa chỉ bị từ chối; đủ địa chỉ tạo được đơn", () -> {
                Fx f = new Fx();
                expect(BusinessException.class, () -> f.app.facade.receiveOrder(f.d.reception,
                    f.builder().method(ReceiveMethod.HOME_PICKUP).addLine(f.d.wash.id(), 2)));
                Order o = f.app.facade.receiveOrder(f.d.reception, f.builder().method(ReceiveMethod.HOME_PICKUP)
                    .pickupAddress("A").returnAddress("B").addLine(f.d.wash.id(), 2));
                eq(ReceiveMethod.HOME_PICKUP, o.method());
            });
        test("QĐ06", "Tăng giá giặt thường sau khi đã tạo đơn, rồi tạo đơn mới",
            "Đơn cũ giữ 161.000 đ; đơn mới tính theo 28.000 đ/kg", () -> {
                Fx f = new Fx();
                Order old = f.storeOrder();
                f.app.catalog.updatePrice(f.d.admin, f.d.wash.id(), 28_000);
                eq(161_000L, f.app.orders.get(old.id()).total());
                Order fresh = f.app.facade.receiveOrder(f.d.reception, f.builder().addLine(f.d.wash.id(), 1));
                eq(28_000L, fresh.total());
            });
        test("QĐ04", "Tạo đơn tại chi nhánh đã ngừng hoạt động",
            "BusinessException", () -> {
                Fx f = new Fx();
                f.app.branches.setActive(f.d.admin, f.d.branch1.id(), false);
                expect(BusinessException.class, () -> f.storeOrder());
            });
        // ---- State ----
        test("State", "Đơn có là ủi đi qua các trạng thái xử lý",
            "Đã tiếp nhận → Đang giặt → Đang ủi → Sẵn sàng giao → Hoàn tất; lịch sử lưu đủ 5 lần", () -> {
                Fx f = new Fx();
                Order o = f.storeOrder();
                List<StatusCode> seen = new ArrayList<>();
                seen.add(f.app.processing.statusOf(o.id()));
                for (int i = 0; i < 4; i++) {
                    StatusChange c = f.app.facade.advance(f.d.processor, o.id());
                    seen.add(c.to());
                }
                eq(List.of(StatusCode.RECEIVED, StatusCode.WASHING, StatusCode.IRONING, StatusCode.READY, StatusCode.COMPLETED), seen);
                eq(5, f.app.processing.history(o.id()).size());
            });
        test("State", "Đơn chỉ giặt (không là ủi) chuyển trạng thái",
            "Bỏ qua bước Đang ủi: Đang giặt → Sẵn sàng giao", () -> {
                Fx f = new Fx();
                Order o = f.app.facade.receiveOrder(f.d.reception, f.builder().addLine(f.d.wash.id(), 3));
                f.advance(o.id(), 2);
                eq(StatusCode.READY, f.app.processing.statusOf(o.id()));
            });
        test("State", "Chuyển trạng thái khi đơn đã hoàn tất",
            "BusinessException", () -> {
                Fx f = new Fx();
                Order o = f.storeOrder();
                f.advance(o.id(), 4);
                expect(BusinessException.class, () -> f.app.facade.advance(f.d.processor, o.id()));
            });
        // ---- Observer và Adapter SMS ----
        test("Observer", "Tạo đơn rồi chuyển trạng thái 3 lần",
            "4 thông báo được lưu; 4 tin nhắn gửi tới số +84901234567", () -> {
                Fx f = new Fx();
                Order o = f.storeOrder();
                f.advance(o.id(), 3);
                eq(4, f.app.notifications.history(o.id()).size());
                eq(4, f.app.smsApi.outbox().size());
                check(f.app.smsApi.outbox().get(0).startsWith("+84901234567"), "sai định dạng số điện thoại");
            });
        test("Observer", "Một bên nhận sự kiện bị lỗi khi đơn đổi trạng thái",
            "Đơn vẫn chuyển trạng thái; lỗi được ghi nhận, không lan ra ngoài", () -> {
                Fx f = new Fx();
                Order o = f.storeOrder();
                f.app.publisher.subscribe(e -> { throw new RuntimeException("lỗi giả lập"); });
                f.app.facade.advance(f.d.processor, o.id());
                eq(StatusCode.WASHING, f.app.processing.statusOf(o.id()));
                eq(1, f.app.publisher.failedDeliveries());
            });
        test("Adapter", "Dịch vụ SMS bên ngoài bị lỗi (mã 500) khi gửi thông báo",
            "Thông báo ghi nhận chưa gửi được; xử lý đơn vẫn tiếp tục", () -> {
                Fx f = new Fx();
                Order o = f.storeOrder();
                f.app.smsApi.setFailing(true);
                f.app.facade.advance(f.d.processor, o.id());
                eq(StatusCode.WASHING, f.app.processing.statusOf(o.id()));
                List<Notification> list = f.app.notifications.history(o.id());
                check(!list.get(list.size() - 1).sent(), "thông báo lẽ ra phải ghi nhận là chưa gửi");
            });
        // ---- Thanh toán ----
        test("Factory Method", "Thanh toán tiền mặt và chuyển khoản",
            "Trạng thái Đã thanh toán, số tiền bằng tổng đơn; mã tham chiếu TM-/CK-", () -> {
                Fx f = new Fx();
                Order o1 = f.storeOrder();
                Payment p1 = f.app.facade.pay(f.d.reception, o1.id(), PaymentMethod.CASH);
                eq(PaymentStatus.PAID, p1.status());
                eq(o1.total(), p1.amount());
                check(p1.reference().startsWith("TM-"), "sai mã tham chiếu tiền mặt");
                Order o2 = f.app.facade.receiveOrder(f.d.reception, f.builder().addLine(f.d.wash.id(), 1));
                Payment p2 = f.app.facade.pay(f.d.reception, o2.id(), PaymentMethod.BANK_TRANSFER);
                check(p2.reference().startsWith("CK-"), "sai mã tham chiếu chuyển khoản");
            });
        test("Adapter", "Thanh toán trực tuyến qua cổng bên ngoài thành công",
            "Đã thanh toán, mã giao dịch bắt đầu bằng TXN", () -> {
                Fx f = new Fx();
                Order o = f.storeOrder();
                Payment p = f.app.facade.pay(f.d.reception, o.id(), PaymentMethod.ONLINE);
                eq(PaymentStatus.PAID, p.status());
                check(p.reference().startsWith("TXN"), "sai mã giao dịch");
            });
        test("Adapter", "Cổng thanh toán từ chối lần đầu, thử lại lần hai",
            "Lần 1 thất bại và đơn vẫn Chưa thanh toán; lần 2 Đã thanh toán", () -> {
                Fx f = new Fx();
                Order o = f.storeOrder();
                f.app.payApi.setFailNext(true);
                Payment fail = f.app.facade.pay(f.d.reception, o.id(), PaymentMethod.ONLINE);
                eq(PaymentStatus.FAILED, fail.status());
                eq(PaymentStatus.UNPAID, f.app.payments.statusOf(o.id()));
                f.app.facade.pay(f.d.reception, o.id(), PaymentMethod.ONLINE);
                eq(PaymentStatus.PAID, f.app.payments.statusOf(o.id()));
            });
        test("QĐ07", "Thanh toán khi đơn đang xử lý; xử lý tiếp khi đã thanh toán",
            "Hai trạng thái thay đổi độc lập với nhau", () -> {
                Fx f = new Fx();
                Order o = f.storeOrder();
                f.advance(o.id(), 3);
                eq(StatusCode.READY, f.app.processing.statusOf(o.id()));
                eq(PaymentStatus.UNPAID, f.app.payments.statusOf(o.id()));
                f.app.facade.pay(f.d.reception, o.id(), PaymentMethod.CASH);
                eq(StatusCode.READY, f.app.processing.statusOf(o.id()));
                f.advance(o.id(), 1);
                eq(PaymentStatus.PAID, f.app.payments.statusOf(o.id()));
            });
        test("QĐ07", "Thanh toán lại một đơn đã thanh toán",
            "BusinessException", () -> {
                Fx f = new Fx();
                Order o = f.storeOrder();
                f.app.facade.pay(f.d.reception, o.id(), PaymentMethod.CASH);
                expect(BusinessException.class, () -> f.app.facade.pay(f.d.reception, o.id(), PaymentMethod.CASH));
            });
        // ---- Giao nhận và GPS ----
        test("Facade, GPS", "Đơn lấy tận nơi: phân công, lấy đồ, trả đồ",
            "Trạng thái giao nhận Chờ phân công → Đã phân công → Đã lấy đồ → Đã trả đồ; đường đi GPS 6 + 6 điểm", () -> {
                Fx f = new Fx();
                Order o = f.app.facade.receiveOrder(f.d.reception, f.builder().method(ReceiveMethod.HOME_PICKUP)
                    .pickupAddress("12 Cầu Giấy").returnAddress("12 Cầu Giấy").addLine(f.d.wash.id(), 2));
                eq(DeliveryStatus.PENDING, f.app.delivery.find(o.id()).status());
                f.app.facade.assignCourier(f.d.reception, o.id(), f.d.courier.id());
                eq(DeliveryStatus.ASSIGNED, f.app.delivery.find(o.id()).status());
                Delivery picked = f.app.facade.pickUp(f.d.courier, o.id());
                eq(DeliveryStatus.PICKED_UP, picked.status());
                eq(6, picked.track().size());
                Delivery done = f.app.facade.deliver(f.d.courier, o.id());
                eq(DeliveryStatus.DELIVERED, done.status());
                eq(12, done.track().size());
            });
        test("Giao nhận", "Phân công đơn cho nhân viên không phải giao nhận; nhân viên giao nhận khác lấy đồ",
            "Phân công sai vai trò: BusinessException; không đúng người được phân công: AccessDeniedException", () -> {
                Fx f = new Fx();
                Order o = f.app.facade.receiveOrder(f.d.reception, f.builder().method(ReceiveMethod.HOME_PICKUP)
                    .pickupAddress("A").returnAddress("B").addLine(f.d.wash.id(), 2));
                expect(BusinessException.class, () -> f.app.facade.assignCourier(f.d.reception, o.id(), f.d.processor.id()));
                Employee other = f.app.staff.register(f.d.admin, "Giao Nhận Khác", Role.COURIER, f.d.branch1.id());
                f.app.facade.assignCourier(f.d.reception, o.id(), f.d.courier.id());
                expect(AccessDeniedException.class, () -> f.app.facade.pickUp(other, o.id()));
            });
        // ---- Phân quyền ----
        test("Phân quyền", "Đối chiếu ma trận AccessPolicy với Bảng 2.5",
            "11 ô thao tác, 13 ô chỉ xem, 26 ô không truy cập; các ô mẫu đúng", () -> {
                int manage = 0, view = 0, none = 0;
                for (Role r : Role.values()) {
                    for (ModuleId m : ModuleId.values()) {
                        switch (AccessPolicy.levelOf(r, m)) {
                            case MANAGE -> manage++;
                            case VIEW -> view++;
                            default -> none++;
                        }
                    }
                }
                eq(11, manage);
                eq(13, view);
                eq(26, none);
                eq(AccessLevel.MANAGE, AccessPolicy.levelOf(Role.RECEPTION, ModuleId.M03));
                eq(AccessLevel.VIEW, AccessPolicy.levelOf(Role.PROCESSOR, ModuleId.M03));
                eq(AccessLevel.NONE, AccessPolicy.levelOf(Role.WAREHOUSE, ModuleId.M03));
                eq(AccessLevel.MANAGE, AccessPolicy.levelOf(Role.WAREHOUSE, ModuleId.M09));
                eq(AccessLevel.NONE, AccessPolicy.levelOf(Role.COURIER, ModuleId.M10));
            });
        test("Phân quyền", "Nhân viên xử lý tạo đơn; nhân viên tiếp nhận đổi giá; nhân viên giao nhận xem báo cáo",
            "Cả ba thao tác đều bị AccessDeniedException", () -> {
                Fx f = new Fx();
                expect(AccessDeniedException.class, () -> f.app.facade.receiveOrder(f.d.processor, f.builder().addLine(f.d.wash.id(), 1)));
                expect(AccessDeniedException.class, () -> f.app.catalog.updatePrice(f.d.reception, f.d.wash.id(), 1_000));
                expect(AccessDeniedException.class, () -> f.app.reports.byBranch(f.d.courier));
            });
        // ---- Khách hàng, kho, báo cáo ----
        test("Khách hàng", "Thêm khách hàng trùng số điện thoại; tìm theo một phần tên",
            "Trùng số bị từ chối; tìm \"Văn\" ra Nguyễn Văn An", () -> {
                Fx f = new Fx();
                expect(BusinessException.class, () -> f.app.customers.create(f.d.reception, "Người khác", "0901234567", "x"));
                eq(1, f.app.customers.search("Văn").size());
            });
        test("QĐ05", "Nhập 20, xuất 15 lít nước giặt rồi xuất 100 lít",
            "Tồn còn 5 và có cảnh báo (dưới ngưỡng 10); xuất 100 bị từ chối", () -> {
                Fx f = new Fx();
                String b = f.d.branch1.id();
                f.app.inventory.receive(f.d.warehouse, b, f.d.detergent.id(), 20);
                f.app.inventory.issue(f.d.warehouse, b, f.d.detergent.id(), 15);
                eq(5, f.app.inventory.quantityOf(b, f.d.detergent.id()));
                List<StockItem> low = f.app.inventory.lowStock(b);
                eq(1, low.size());
                expect(BusinessException.class, () -> f.app.inventory.issue(f.d.warehouse, b, f.d.detergent.id(), 100));
            });
        test("QĐ04", "Báo cáo theo chi nhánh với 2 đơn ở chi nhánh 1 (1 đã thanh toán) và 1 đơn đã thanh toán ở chi nhánh 2",
            "Chi nhánh 1: 2 đơn, doanh thu 161.000 đ; chi nhánh 2: 1 đơn, doanh thu 28.000 đ", () -> {
                Fx f = new Fx();
                Order o1 = f.storeOrder();
                f.app.facade.receiveOrder(f.d.reception, f.builder().addLine(f.d.dry.id(), 2));
                f.app.facade.pay(f.d.reception, o1.id(), PaymentMethod.CASH);
                Order o3 = f.app.facade.receiveOrder(f.d.reception,
                    f.app.orderController.newOrder().customer(f.d.customerB.id()).branch(f.d.branch2.id()).addLine(f.d.ironKg.id(), 1).addLine(f.d.dry.id(), 1));
                f.app.facade.pay(f.d.reception, o3.id(), PaymentMethod.CASH);
                List<BranchReport> r = f.app.reports.byBranch(f.d.admin);
                eq(2, r.get(0).orderCount());
                eq(161_000L, r.get(0).revenue());
                eq(1, r.get(1).orderCount());
                eq(28_000L, r.get(1).revenue());
            });
        test("FR03", "Xem lịch sử đơn hàng của từng khách hàng",
            "Khách An có 2 đơn, khách Bình chưa có đơn nào", () -> {
                Fx f = new Fx();
                f.storeOrder();
                f.app.facade.receiveOrder(f.d.reception, f.builder().addLine(f.d.dry.id(), 1));
                eq(2, f.app.facade.customerHistory(f.d.customerA.id()).size());
                eq(0, f.app.facade.customerHistory(f.d.customerB.id()).size());
            });
    }

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        register();
        int pass = 0;
        int n = 0;
        for (Case c : CASES) {
            n++;
            String id = String.format("TC%02d", n);
            String result;
            String detail = "";
            try {
                c.body().run();
                result = "PASS";
                pass++;
            } catch (Throwable t) {
                result = "FAIL";
                detail = " -- " + t;
            }
            out.println(String.join(" | ", id, c.group(), c.description(), c.expected(), result) + detail);
        }
        out.println();
        out.println("TỔNG KẾT: " + pass + "/" + CASES.size() + " ca kiểm thử đạt.");
        System.exit(pass == CASES.size() ? 0 : 1);
    }
}
