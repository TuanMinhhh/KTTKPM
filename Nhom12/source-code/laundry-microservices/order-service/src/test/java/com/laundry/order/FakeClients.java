package com.laundry.order;

import com.laundry.common.BusinessException;
import com.laundry.common.NotFoundException;
import com.laundry.order.client.BranchClient;
import com.laundry.order.client.CatalogClient;
import com.laundry.order.client.PaymentClient;
import com.laundry.order.client.ProcessingClient;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Bản giả (fake) của các service khác để kiểm thử order-service độc lập,
 * không cần chạy catalog/branch/processing/payment-service thật.
 */
final class FakeClients {
    private FakeClients() {}

    /** Giả lập catalog-service với cùng bảng giá như dữ liệu mẫu. */
    static final class Catalog implements CatalogClient {
        record Item(String name, String unit, long price, String type) {}

        final Map<String, Item> items = new HashMap<>(Map.of(
            "DV001", new Item("Giặt thường", "KG", 25_000, "WASH"),
            "DV002", new Item("Sấy khô", "KG", 10_000, "DRY"),
            "DV003", new Item("Là ủi theo kg", "KG", 18_000, "IRON"),
            "DV004", new Item("Là ủi theo món", "ITEM", 12_000, "IRON")));

        @Override
        public Quote quote(String serviceId, double quantity) {
            Item i = items.get(serviceId);
            if (i == null) {
                throw new NotFoundException("Không tìm thấy dịch vụ " + serviceId);
            }
            long amount = "KG".equals(i.unit()) ? Math.round(i.price() * quantity) : i.price() * (long) quantity;
            return new Quote(serviceId, i.name(), i.unit(), i.price(), quantity, amount, List.of(i.type()));
        }

        void changePrice(String id, long price) {
            Item i = items.get(id);
            items.put(id, new Item(i.name(), i.unit(), price, i.type()));
        }
    }

    /** Giả lập branch-service với 2 chi nhánh. */
    static final class Branch implements BranchClient {
        final Map<String, BranchClient.Branch> data = new LinkedHashMap<>(Map.of(
            "CN001", new BranchClient.Branch("CN001", "Chi nhánh Cầu Giấy", "", "", true),
            "CN002", new BranchClient.Branch("CN002", "Chi nhánh Thanh Xuân", "", "", true)));

        @Override
        public BranchClient.Branch get(String id) {
            BranchClient.Branch b = data.get(id);
            if (b == null) {
                throw new NotFoundException("Không tìm thấy chi nhánh " + id);
            }
            return b;
        }

        @Override
        public List<BranchClient.Branch> all() {
            return data.values().stream().sorted((a, b) -> a.id().compareTo(b.id())).toList();
        }

        void deactivate(String id) {
            BranchClient.Branch b = data.get(id);
            data.put(id, new BranchClient.Branch(b.id(), b.name(), b.address(), b.phone(), false));
        }
    }

    /** Giả lập processing-service: ghi nhận các yêu cầu khởi tạo hồ sơ xử lý và trạng thái của từng đơn. */
    static final class Processing implements ProcessingClient {
        final List<StartRequest> started = new ArrayList<>();
        final Map<String, String> statuses = new LinkedHashMap<>();
        boolean down;

        @Override
        public ProcessingClient.Processing start(StartRequest request) {
            if (down) {
                throw new com.laundry.common.RemoteServiceException(503, "Service processing-service hiện không khả dụng.");
            }
            started.add(request);
            statuses.put(request.orderId(), "RECEIVED");
            return new ProcessingClient.Processing(request.orderId(), "RECEIVED", "Đã tiếp nhận");
        }

        @Override
        public ProcessingClient.Processing get(String orderId) {
            return new ProcessingClient.Processing(orderId, statuses.getOrDefault(orderId, "RECEIVED"), "");
        }

        @Override
        public List<ProcessingClient.Processing> all() {
            if (down) {
                throw new com.laundry.common.RemoteServiceException(503, "Service processing-service hiện không khả dụng.");
            }
            return statuses.entrySet().stream()
                .map(e -> new ProcessingClient.Processing(e.getKey(), e.getValue(), "")).toList();
        }
    }

    /** Giả lập payment-service. */
    static final class Payment implements PaymentClient {
        final List<PaymentClient.Payment> payments = new ArrayList<>();

        @Override
        public PaymentClient.Payment pay(PayRequest r) {
            boolean paid = payments.stream().anyMatch(p -> p.orderId().equals(r.orderId()) && "PAID".equals(p.status()));
            if (paid) {
                throw new BusinessException("Đơn hàng " + r.orderId() + " đã được thanh toán.");
            }
            PaymentClient.Payment p = new PaymentClient.Payment("TT" + (payments.size() + 1), r.orderId(), r.method(),
                r.amount(), "PAID", "TM-" + r.orderId(), LocalDateTime.now(), "OK");
            payments.add(p);
            return p;
        }

        @Override
        public TransferInfo transferInfo(TransferRequest r) {
            return new TransferInfo("Ngan hang gia lap", "0000123456789", "CHUOI GIAT UI DEMO", r.amount(),
                "GIATUI " + r.orderId(), "QR");
        }

        @Override
        public PaymentStatus statusOf(String orderId) {
            long paid = payments.stream().filter(p -> p.orderId().equals(orderId) && "PAID".equals(p.status()))
                .mapToLong(PaymentClient.Payment::amount).sum();
            return new PaymentStatus(orderId, paid > 0 ? "PAID" : "UNPAID", paid > 0 ? "Đã thanh toán" : "Chưa thanh toán", paid);
        }

        @Override
        public List<PaymentClient.Payment> all() {
            return payments;
        }
    }
}
