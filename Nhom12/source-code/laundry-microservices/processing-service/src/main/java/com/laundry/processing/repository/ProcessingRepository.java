package com.laundry.processing.repository;

import com.laundry.common.db.Db;
import com.laundry.processing.domain.OrderProcessing;
import com.laundry.processing.domain.StatusChange;
import com.laundry.processing.domain.StatusCode;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * Kho dữ liệu hồ sơ xử lý của processing-service (data/processing-service.db).
 * Bảng processings giữ trạng thái HIỆN TẠI (mẫu State lưu dưới dạng mã: RECEIVED, WASHING...);
 * bảng status_changes giữ lịch sử mọi lần đổi trạng thái.
 */
@Repository
public class ProcessingRepository {
    private final Db db;

    public ProcessingRepository(Db db) {
        this.db = db;
        db.jdbc().execute("""
            CREATE TABLE IF NOT EXISTS processings (
                order_id         TEXT PRIMARY KEY,   -- mã đơn do order-service cấp
                customer_id      TEXT NOT NULL,
                customer_phone   TEXT NOT NULL,
                branch_id        TEXT NOT NULL,
                requires_ironing INTEGER NOT NULL,
                home_delivery    INTEGER NOT NULL,   -- 1 = giao tận nhà, 0 = khách tự đến lấy
                status           TEXT NOT NULL       -- RECEIVED / WASHING / IRONING / READY / DELIVERING / COMPLETED
            )""");
        db.jdbc().execute("""
            CREATE TABLE IF NOT EXISTS status_changes (
                order_id    TEXT NOT NULL REFERENCES processings(order_id),
                seq         INTEGER NOT NULL,
                from_status TEXT,                    -- NULL ở lần đầu tiên (vừa tiếp nhận)
                to_status   TEXT NOT NULL,
                by_employee TEXT,
                time        TEXT NOT NULL,
                PRIMARY KEY (order_id, seq)
            )""");
    }

    /** Ghi trạng thái hiện tại và lịch sử trong cùng một giao dịch. */
    public OrderProcessing save(OrderProcessing p) {
        db.inTransaction(() -> {
            db.jdbc().update("""
                INSERT INTO processings (order_id, customer_id, customer_phone, branch_id, requires_ironing, home_delivery, status)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (order_id) DO UPDATE SET status = excluded.status""",
                p.orderId(), p.customerId(), p.customerPhone(), p.branchId(), p.requiresIroning() ? 1 : 0,
                p.homeDelivery() ? 1 : 0, p.status().name());
            db.jdbc().update("DELETE FROM status_changes WHERE order_id = ?", p.orderId());
            int seq = 0;
            for (StatusChange c : p.history()) {
                db.jdbc().update("""
                    INSERT INTO status_changes (order_id, seq, from_status, to_status, by_employee, time) VALUES (?, ?, ?, ?, ?, ?)""",
                    p.orderId(), ++seq, c.from() == null ? null : c.from().name(), c.to().name(), c.byEmployeeId(),
                    Db.time(c.time()));
            }
        });
        return p;
    }

    public Optional<OrderProcessing> findByOrderId(String orderId) {
        return db.jdbc().query("SELECT * FROM processings WHERE order_id = ?", this::map, orderId).stream().findFirst();
    }

    public List<OrderProcessing> findAll() {
        return db.jdbc().query("SELECT * FROM processings ORDER BY order_id", this::map);
    }

    private OrderProcessing map(ResultSet rs, int row) throws SQLException {
        String orderId = rs.getString("order_id");
        List<StatusChange> history = db.jdbc().query(
            "SELECT * FROM status_changes WHERE order_id = ? ORDER BY seq", (h, i) -> new StatusChange(orderId,
                h.getString("from_status") == null ? null : StatusCode.valueOf(h.getString("from_status")),
                StatusCode.valueOf(h.getString("to_status")), h.getString("by_employee"), Db.time(h.getString("time"))),
            orderId);
        return OrderProcessing.restore(orderId, rs.getString("customer_id"), rs.getString("customer_phone"),
            rs.getString("branch_id"), rs.getInt("requires_ironing") == 1, rs.getInt("home_delivery") == 1,
            StatusCode.valueOf(rs.getString("status")), history);
    }
}
