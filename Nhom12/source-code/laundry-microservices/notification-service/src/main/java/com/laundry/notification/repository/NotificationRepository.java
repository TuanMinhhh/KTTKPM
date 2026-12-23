package com.laundry.notification.repository;

import com.laundry.common.IdGenerator;
import com.laundry.common.db.Db;
import com.laundry.notification.domain.Notification;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.springframework.stereotype.Repository;

/** Kho dữ liệu thông báo của notification-service (bảng notifications trong data/notification-service.db). */
@Repository
public class NotificationRepository {
    private final Db db;

    public NotificationRepository(Db db) {
        this.db = db;
        db.jdbc().execute("""
            CREATE TABLE IF NOT EXISTS notifications (
                id          TEXT PRIMARY KEY,
                customer_id TEXT,
                order_id    TEXT,
                phone       TEXT,
                content     TEXT NOT NULL,
                time        TEXT NOT NULL,
                sent        INTEGER NOT NULL   -- 1 = đã gửi SMS, 0 = gửi thất bại hoặc SMS đang tắt
            )""");
        db.jdbc().queryForList("SELECT id FROM notifications", String.class).forEach(IdGenerator::seen);
    }

    public Notification save(Notification n) {
        db.jdbc().update("""
            INSERT INTO notifications (id, customer_id, order_id, phone, content, time, sent) VALUES (?, ?, ?, ?, ?, ?, ?)""",
            n.id(), n.customerId(), n.orderId(), n.phone(), n.content(), Db.time(n.time()), n.sent() ? 1 : 0);
        return n;
    }

    public List<Notification> findByOrderId(String orderId) {
        return db.jdbc().query("SELECT * FROM notifications WHERE order_id = ? ORDER BY rowid", this::map, orderId);
    }

    public List<Notification> findAll() {
        return db.jdbc().query("SELECT * FROM notifications ORDER BY rowid", this::map);
    }

    private Notification map(ResultSet rs, int row) throws SQLException {
        return new Notification(rs.getString("id"), rs.getString("customer_id"), rs.getString("order_id"),
            rs.getString("phone"), rs.getString("content"), Db.time(rs.getString("time")), rs.getInt("sent") == 1);
    }
}
