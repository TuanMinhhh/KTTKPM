package com.laundry.processing.controller;

import com.laundry.common.security.CurrentUser;
import com.laundry.processing.domain.OrderProcessing;
import com.laundry.processing.domain.StatusChange;
import com.laundry.processing.service.ProcessingService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** REST API xử lý đơn (M04). */
@RestController
@RequestMapping("/api/processing")
public class ProcessingController {
    private final ProcessingService processing;

    public ProcessingController(ProcessingService processing) {
        this.processing = processing;
    }

    public record HistoryView(String from, String to, String toLabel, String by, LocalDateTime time) {}

    public record ProcessingView(String orderId, String customerId, String branchId, boolean requiresIroning,
                                 String status, String statusLabel, List<HistoryView> history) {

        static ProcessingView of(OrderProcessing p) {
            List<HistoryView> h = p.history().stream().map(ProcessingView::history).toList();
            return new ProcessingView(p.orderId(), p.customerId(), p.branchId(), p.requiresIroning(),
                p.status().name(), p.status().label(), h);
        }

        private static HistoryView history(StatusChange c) {
            return new HistoryView(c.from() == null ? null : c.from().name(), c.to().name(), c.to().label(),
                c.byEmployeeId(), c.time());
        }
    }

    /** API nội bộ: order-service gọi ngay sau khi tạo đơn (Gateway chặn khi gọi từ bên ngoài). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProcessingView start(CurrentUser actor, @RequestBody ProcessingService.StartRequest req) {
        return ProcessingView.of(processing.start(actor, req));
    }

    @GetMapping
    public List<ProcessingView> all(CurrentUser actor) {
        return processing.all(actor).stream().map(ProcessingView::of).toList();
    }

    @GetMapping("/{orderId}")
    public ProcessingView get(CurrentUser actor, @PathVariable String orderId) {
        return ProcessingView.of(processing.find(actor, orderId));
    }

    @PutMapping("/{orderId}/next")
    public ProcessingView advance(CurrentUser actor, @PathVariable String orderId) {
        processing.advance(actor, orderId);
        return ProcessingView.of(processing.find(orderId));
    }

    /** Số lần gửi thông báo thất bại (ví dụ khi notification-service tắt) – dùng để minh họa cô lập lỗi. */
    @GetMapping("/stats/failed-notifications")
    public Map<String, Integer> failedNotifications(CurrentUser actor) {
        return Map.of("failedNotifications", processing.failedNotifications(actor));
    }
}
