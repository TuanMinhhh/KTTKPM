package com.laundry.presentation;

import com.laundry.Application;
import com.laundry.DemoData;
import com.laundry.business.branch.StockItem;
import com.laundry.business.catalog.ServiceComponent;
import com.laundry.business.catalog.ServicePackage;
import com.laundry.business.order.Order;
import com.laundry.business.order.ReceiveMethod;
import com.laundry.business.payment.PaymentMethod;
import com.laundry.common.AccessDeniedException;
import com.laundry.common.BusinessException;
import com.laundry.common.Money;
import java.util.List;

/** Kịch bản demo chạy tuần tự các chức năng chính và các quy tắc nghiệp vụ của hệ thống. */
public final class DemoScenario {
    private final Application app;
    private final DemoData d;

    public DemoScenario(Application app, DemoData data) {
        this.app = app;
        this.d = data;
    }

    public void run() {
        ConsoleView.title("DEMO: HỆ THỐNG QUẢN LÝ DỊCH VỤ GIẶT ỦI");
        step1Catalog();
        step2StoreOrder();
        step3PriceSnapshot();
        step4Processing();
        step5Payment();
        step6HomePickup();
        step7AccessControl();
        step8Inventory();
        step9Report();
        ConsoleView.title("KẾT THÚC DEMO");
    }

    private void step1Catalog() {
        ConsoleView.title("1. Dịch vụ, gói dịch vụ và tính giá (Composite, Strategy, Prototype)");
        for (ServiceComponent s : app.catalog.all()) {
            String kind = s instanceof ServicePackage p ? "gói gồm " + p.leafCount() + " dịch vụ, giảm " + p.discountPercent() + "%" : "dịch vụ đơn";
            ConsoleView.line(String.format("%s | %-20s | %s/%s | %s", s.id(), s.name(), Money.format(s.unitPrice()), s.unit().label(), kind));
        }
        ServicePackage summer = app.catalog.copyPackage(d.admin, d.combo.id(), "Combo Mùa hè", 15);
        ConsoleView.step("Nhân bản gói mẫu (Prototype): " + summer.name());
        ConsoleView.line(String.format("%s | %s/%s | giảm %d%% (gói gốc vẫn giảm %d%%)", summer.id(),
            Money.format(summer.unitPrice()), summer.unit().label(), summer.discountPercent(), d.combo.discountPercent()));
        ConsoleView.step("Strategy: 2,5 kg giặt thường = " + Money.format(d.wash.priceFor(2.5)) + "; 3 món là ủi = " + Money.format(d.ironItem.priceFor(3)));
    }

    private void step2StoreOrder() {
        ConsoleView.title("2. Tạo đơn khách mang đến cửa hàng (Builder, Facade)");
        Order o = app.orderController.receive(d.reception, app.orderController.newOrder()
            .customer(d.customerA.id()).branch(d.branch1.id())
            .method(ReceiveMethod.AT_STORE)
            .addLine(d.wash.id(), 5).addLine(d.ironItem.id(), 3));
        app.orderController.printSummary(o.id());
    }

    private void step3PriceSnapshot() {
        ConsoleView.title("3. QĐ06: giá được lưu tại thời điểm tạo đơn");
        app.catalog.updatePrice(d.admin, d.wash.id(), 28_000);
        ConsoleView.step("Quản trị viên tăng giá giặt thường từ 25.000 đ lên 28.000 đ/kg");
        Order old = app.orders.get("DH001");
        ConsoleView.line("Đơn DH001 (tạo trước khi đổi giá) vẫn có tổng tiền " + Money.format(old.total()));
        ConsoleView.line("1 kg giặt thường theo giá mới: " + Money.format(d.wash.priceFor(1)));
    }

    private void step4Processing() {
        ConsoleView.title("4. Xử lý đơn qua các trạng thái và thông báo tự động (State, Observer, Adapter)");
        for (int i = 0; i < 3; i++) {
            app.orderController.advance(d.processor, "DH001");
        }
        ConsoleView.step("Tin nhắn đã gửi tới khách (qua Adapter SMS):");
        for (String sms : app.smsApi.outbox()) {
            ConsoleView.line(sms);
        }
    }

    private void step5Payment() {
        ConsoleView.title("5. Thanh toán độc lập với xử lý (QĐ07, Factory Method, Adapter)");
        ConsoleView.step("Đơn DH001 đã Sẵn sàng giao nhưng chưa thanh toán:");
        app.orderController.printSummary("DH001");
        ConsoleView.step("Thanh toán trực tuyến: lần 1 bị cổng từ chối, lần 2 thành công:");
        app.payApi.setFailNext(true);
        app.orderController.pay(d.reception, "DH001", PaymentMethod.ONLINE);
        app.orderController.printSummary("DH001");
        app.orderController.pay(d.reception, "DH001", PaymentMethod.ONLINE);
        app.orderController.printSummary("DH001");
        ConsoleView.step("Thanh toán không làm đổi trạng thái xử lý; nhân viên xử lý hoàn tất đơn:");
        app.orderController.advance(d.processor, "DH001");
        app.orderController.printSummary("DH001");
        attempt("Thanh toán lại đơn đã thanh toán", () -> app.orderController.pay(d.reception, "DH001", PaymentMethod.CASH));
        ConsoleView.step("Đơn DH002 tại chi nhánh Thanh Xuân (giặt khô và combo), thanh toán tiền mặt:");
        Order o2 = app.orderController.receive(d.reception, app.orderController.newOrder()
            .customer(d.customerB.id()).branch(d.branch2.id()).method(ReceiveMethod.AT_STORE)
            .addLine(d.dryClean.id(), 2).addLine(d.combo.id(), 3));
        app.orderController.pay(d.reception, o2.id(), PaymentMethod.CASH);
        app.orderController.printSummary(o2.id());
    }

    private void step6HomePickup() {
        ConsoleView.title("6. Đơn lấy đồ tận nơi, phân công giao nhận và GPS mô phỏng (QĐ01-QĐ03)");
        attempt("Đơn lấy tận nơi nhưng thiếu địa chỉ (QĐ02)", () ->
            app.orderController.receive(d.reception, app.orderController.newOrder()
                .customer(d.customerA.id()).branch(d.branch1.id())
                .method(ReceiveMethod.HOME_PICKUP).addLine(d.wash.id(), 4)));
        Order o3 = app.orderController.receive(d.reception, app.orderController.newOrder()
            .customer(d.customerA.id()).branch(d.branch1.id()).method(ReceiveMethod.HOME_PICKUP)
            .pickupAddress("12 Cầu Giấy, Hà Nội").returnAddress("12 Cầu Giấy, Hà Nội")
            .addLine(d.wash.id(), 4).addLine(d.dry.id(), 4));
        app.orderController.assignCourier(d.reception, o3.id(), d.courier.id());
        app.orderController.pickUp(d.courier, o3.id());
        app.orderController.advance(d.processor, o3.id());
        app.orderController.advance(d.processor, o3.id());
        app.orderController.deliver(d.courier, o3.id());
        app.orderController.advance(d.processor, o3.id());
        app.orderController.pay(d.reception, o3.id(), PaymentMethod.BANK_TRANSFER);
        app.orderController.printSummary(o3.id());
    }

    private void step7AccessControl() {
        ConsoleView.title("7. Phân quyền theo vai trò (NFR02, Bảng 2.5)");
        attempt("Nhân viên xử lý thử tạo đơn hàng", () ->
            app.orderController.receive(d.processor, app.orderController.newOrder()
                .customer(d.customerA.id()).branch(d.branch1.id()).addLine(d.wash.id(), 1)));
        attempt("Nhân viên tiếp nhận thử đổi giá dịch vụ", () -> app.catalog.updatePrice(d.reception, d.wash.id(), 1));
        attempt("Nhân viên giao nhận thử xem báo cáo", () -> app.reportController.print(d.courier));
    }

    private void step8Inventory() {
        ConsoleView.title("8. Kho vật tư theo chi nhánh (QĐ05)");
        app.inventory.receive(d.warehouse, d.branch1.id(), d.detergent.id(), 20);
        ConsoleView.ok("Nhập 20 lít nước giặt vào " + d.branch1.name());
        app.inventory.issue(d.warehouse, d.branch1.id(), d.detergent.id(), 15);
        ConsoleView.ok("Xuất 15 lít, tồn còn " + app.inventory.quantityOf(d.branch1.id(), d.detergent.id()) + " lít");
        List<StockItem> low = app.inventory.lowStock(d.branch1.id());
        for (StockItem s : low) {
            ConsoleView.line("CẢNH BÁO tồn thấp: " + app.inventory.materialName(s.materialId()) + " còn " + s.quantity());
        }
        attempt("Xuất 100 lít khi chỉ còn 5 lít", () -> app.inventory.issue(d.warehouse, d.branch1.id(), d.detergent.id(), 100));
    }

    private void step9Report() {
        ConsoleView.title("9. Báo cáo thống kê theo chi nhánh (QĐ04)");
        app.reportController.print(d.admin);
    }

    private void attempt(String label, Runnable action) {
        ConsoleView.step(label);
        try {
            action.run();
            ConsoleView.line("(không bị từ chối)");
        } catch (AccessDeniedException | BusinessException e) {
            ConsoleView.denied(e.getMessage());
        }
    }
}
