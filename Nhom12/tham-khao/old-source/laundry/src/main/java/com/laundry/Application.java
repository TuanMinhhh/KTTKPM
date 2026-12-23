package com.laundry;

import com.laundry.business.branch.BranchService;
import com.laundry.business.branch.InventoryService;
import com.laundry.business.catalog.CatalogService;
import com.laundry.business.customer.CustomerService;
import com.laundry.business.delivery.DeliveryService;
import com.laundry.business.facade.OrderProcessFacade;
import com.laundry.business.notification.NotificationService;
import com.laundry.business.order.OrderService;
import com.laundry.business.payment.PaymentService;
import com.laundry.business.processing.OrderStatusPublisher;
import com.laundry.business.processing.ProcessingService;
import com.laundry.business.report.ReportService;
import com.laundry.business.staff.AuthorizationService;
import com.laundry.business.staff.StaffService;
import com.laundry.common.IdGenerator;
import com.laundry.common.SystemConfig;
import com.laundry.data.*;
import com.laundry.integration.*;
import com.laundry.presentation.OrderController;
import com.laundry.presentation.ReportController;

/**
 * Điểm lắp ráp (composition root): tạo các đối tượng của mọi tầng và nối chúng với nhau
 * bằng cách truyền qua hàm khởi tạo (constructor injection).
 */
public final class Application {
    // Tầng tích hợp (mô phỏng)
    public final ExternalPayApi payApi = new ExternalPayApi();
    public final ExternalSmsApi smsApi = new ExternalSmsApi();

    // Tầng nghiệp vụ
    public final AuthorizationService auth = new AuthorizationService();
    public final StaffService staff;
    public final BranchService branches;
    public final InventoryService inventory;
    public final CatalogService catalog;
    public final CustomerService customers;
    public final OrderService orders;
    public final OrderStatusPublisher publisher = new OrderStatusPublisher();
    public final ProcessingService processing;
    public final DeliveryService delivery;
    public final PaymentService payments;
    public final NotificationService notifications;
    public final ReportService reports;
    public final OrderProcessFacade facade;

    // Tầng trình bày
    public final OrderController orderController;
    public final ReportController reportController;

    private Application() {
        staff = new StaffService(new InMemoryEmployeeRepository(), auth);
        branches = new BranchService(new InMemoryBranchRepository(), auth);
        inventory = new InventoryService(new InMemoryInventoryRepository(), auth, branches);
        catalog = new CatalogService(new InMemoryCatalogRepository(), auth);
        customers = new CustomerService(new InMemoryCustomerRepository(), auth);
        orders = new OrderService(new InMemoryOrderRepository(), auth, customers, branches, staff);
        processing = new ProcessingService(new InMemoryProcessingRepository(), auth, publisher);
        delivery = new DeliveryService(new InMemoryDeliveryRepository(), auth, orders, staff, new SimulatedGpsProvider());
        payments = new PaymentService(new InMemoryPaymentRepository(), auth, orders, new PaymentGatewayAdapter(payApi));
        notifications = new NotificationService(customers, new SmsSenderAdapter(smsApi), new InMemoryNotificationRepository());
        publisher.subscribe(notifications);
        reports = new ReportService(orders, payments, branches, auth);
        facade = new OrderProcessFacade(orders, customers, branches, processing, delivery, payments);
        orderController = new OrderController(facade, catalog);
        reportController = new ReportController(reports);
    }

    /** Tạo một ứng dụng mới với trạng thái sạch (dùng cho demo và kiểm thử). */
    public static Application create() {
        IdGenerator.reset();
        SystemConfig.getInstance().resetDefaults();
        return new Application();
    }
}
