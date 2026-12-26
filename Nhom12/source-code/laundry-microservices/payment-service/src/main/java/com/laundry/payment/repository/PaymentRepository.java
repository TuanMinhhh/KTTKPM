package com.laundry.payment.repository;

import com.laundry.common.IdGenerator;
import com.laundry.common.db.Db;
import com.laundry.payment.domain.Payment;
import com.laundry.payment.domain.PaymentMethod;
import com.laundry.payment.domain.PaymentStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.springframework.stereotype.Repository;

/**
 * Kho dữ liệu thanh toán của payment-service (bảng payments trong data/payment-service.db).
 * Mỗi lần thu tiền (thành công hay thất bại) là một dòng; chỉ thêm, không sửa, không xóa.
 */
@Repository
public class PaymentRepository {
    private final Db db;

    public PaymentRepository(Db db) {
        this.db = db;
        db.jdbc().execute("""
            CREATE TABLE IF NOT EXISTS payments (
                id        TEXT PRIMARY KEY,
                order_id  TEXT NOT NULL,     -- mã đơn của order-service (không có khóa ngoại sang CSDL khác)
                method    TEXT NOT NULL,     -- CASH / BANK_TRANSFER
                amount    INTEGER NOT NULL,
                status    TEXT NOT NULL,     -- PAID / FAILED
                reference TEXT,
                time      TEXT NOT NULL,
                message   TEXT
            )""");
        db.jdbc().queryForList("SELECT id FROM payments", String.class).forEach(IdGenerator::seen);
    }

    public Payment save(Payment p) {
        db.jdbc().update("""
            INSERT INTO payments (id, order_id, method, amount, status, reference, time, message)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)""",
            p.id(), p.orderId(), p.method().name(), p.amount(), p.status().name(), p.reference(),
            Db.time(p.time()), p.message());
        return p;
    }

    public List<Payment> findByOrderId(String orderId) {
        return db.jdbc().query("SELECT * FROM payments WHERE order_id = ? ORDER BY rowid", this::map, orderId);
    }

    public List<Payment> findAll() {
        return db.jdbc().query("SELECT * FROM payments ORDER BY rowid", this::map);
    }

    private Payment map(ResultSet rs, int row) throws SQLException {
        return new Payment(rs.getString("id"), rs.getString("order_id"), method(rs.getString("method")),
            rs.getLong("amount"), PaymentStatus.valueOf(rs.getString("status")), rs.getString("reference"),
            Db.time(rs.getString("time")), rs.getString("message"));
    }

    /** Dữ liệu cũ có thể còn phương thức ONLINE (đã bỏ) – đọc thành chuyển khoản để không lỗi khi khởi động. */
    private static PaymentMethod method(String code) {
        return "ONLINE".equals(code) ? PaymentMethod.BANK_TRANSFER : PaymentMethod.valueOf(code);
    }
}
