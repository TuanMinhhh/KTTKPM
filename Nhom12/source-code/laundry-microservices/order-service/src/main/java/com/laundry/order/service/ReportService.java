package com.laundry.order.service;

import com.laundry.common.security.AccessLevel;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.ModuleId;
import com.laundry.order.client.BranchClient;
import com.laundry.order.client.PaymentClient;
import com.laundry.order.domain.Order;
import com.laundry.order.domain.OrderLine;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * M10: thống kê theo chi nhánh (QĐ04). Doanh thu chỉ tính các khoản đã thanh toán.
 * Gộp dữ liệu từ 3 nguồn: đơn hàng (của mình), chi nhánh (branch-service), thanh toán (payment-service).
 */
@Service
public class ReportService {
    private final OrderService orders;
    private final BranchClient branches;
    private final PaymentClient payments;
    private final AuthorizationService auth;

    public ReportService(OrderService orders, BranchClient branches, PaymentClient payments, AuthorizationService auth) {
        this.orders = orders;
        this.branches = branches;
        this.payments = payments;
        this.auth = auth;
    }

    public record BranchReport(String branchId, String branchName, int orderCount, long revenue) {}

    public List<BranchReport> byBranch(CurrentUser actor) {
        auth.require(actor, ModuleId.M10, AccessLevel.VIEW);
        Map<String, Long> paidByOrder = payments.all().stream()
            .filter(p -> "PAID".equals(p.status()))
            .collect(Collectors.groupingBy(PaymentClient.Payment::orderId,
                Collectors.summingLong(PaymentClient.Payment::amount)));
        List<BranchReport> result = new ArrayList<>();
        for (BranchClient.Branch b : branches.all()) {
            List<Order> list = orders.byBranch(b.id());
            long revenue = list.stream().mapToLong(o -> paidByOrder.getOrDefault(o.id(), 0L)).sum();
            result.add(new BranchReport(b.id(), b.name(), list.size(), revenue));
        }
        return result;
    }

    /** Số lần mỗi dịch vụ được sử dụng trong tất cả đơn hàng. */
    public Map<String, Integer> serviceUsage(CurrentUser actor) {
        auth.require(actor, ModuleId.M10, AccessLevel.VIEW);
        Map<String, Integer> usage = new LinkedHashMap<>();
        for (Order o : orders.all()) {
            for (OrderLine l : o.lines()) {
                usage.merge(l.serviceName(), 1, Integer::sum);
            }
        }
        return usage;
    }
}
