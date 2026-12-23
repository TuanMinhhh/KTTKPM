package com.laundry.presentation;

import com.laundry.business.report.BranchReport;
import com.laundry.business.report.ReportService;
import com.laundry.business.staff.Employee;
import com.laundry.common.Money;
import java.util.Map;

public class ReportController {
    private final ReportService reports;

    public ReportController(ReportService reports) {
        this.reports = reports;
    }

    public void print(Employee actor) {
        for (BranchReport r : reports.byBranch(actor)) {
            ConsoleView.line(String.format("%s (%s): %d đơn, doanh thu đã thu %s",
                r.branchName(), r.branchId(), r.orderCount(), Money.format(r.revenue())));
        }
        ConsoleView.line("Tổng doanh thu đã thu: " + Money.format(reports.totalRevenue(actor)));
        for (Map.Entry<String, Integer> e : reports.serviceUsage(actor).entrySet()) {
            ConsoleView.line("Dịch vụ \"" + e.getKey() + "\": " + e.getValue() + " lượt");
        }
    }
}
