package com.laundry.business.report;

import com.laundry.business.branch.Branch;
import com.laundry.business.branch.BranchApi;
import com.laundry.business.order.Order;
import com.laundry.business.order.OrderApi;
import com.laundry.business.order.OrderLine;
import com.laundry.business.payment.PaymentApi;
import com.laundry.business.staff.AccessLevel;
import com.laundry.business.staff.AuthorizationService;
import com.laundry.business.staff.Employee;
import com.laundry.business.staff.ModuleId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Module M10: thống kê theo chi nhánh (QĐ04). Doanh thu chỉ tính các khoản đã thanh toán. */
public class ReportService {
    private final OrderApi orders;
    private final PaymentApi payments;
    private final BranchApi branches;
    private final AuthorizationService auth;

    public ReportService(OrderApi orders, PaymentApi payments, BranchApi branches, AuthorizationService auth) {
        this.orders = orders;
        this.payments = payments;
        this.branches = branches;
        this.auth = auth;
    }

    public List<BranchReport> byBranch(Employee actor) {
        auth.require(actor, ModuleId.M10, AccessLevel.VIEW);
        List<BranchReport> result = new ArrayList<>();
        for (Branch b : branches.all()) {
            List<Order> list = orders.byBranch(b.id());
            long revenue = list.stream().mapToLong(o -> payments.paidAmount(o.id())).sum();
            result.add(new BranchReport(b.id(), b.name(), list.size(), revenue));
        }
        return result;
    }

    public long totalRevenue(Employee actor) {
        return byBranch(actor).stream().mapToLong(BranchReport::revenue).sum();
    }

    /** Số lần mỗi dịch vụ được sử dụng trong tất cả đơn hàng. */
    public Map<String, Integer> serviceUsage(Employee actor) {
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
