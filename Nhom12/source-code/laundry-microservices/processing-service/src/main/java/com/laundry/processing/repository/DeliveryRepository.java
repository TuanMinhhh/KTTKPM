package com.laundry.processing.repository;

import com.laundry.common.db.Db;
import com.laundry.processing.domain.Delivery;
import com.laundry.processing.domain.DeliveryStatus;
import com.laundry.processing.domain.GpsPoint;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * Kho dữ liệu giao nhận của processing-service: bảng deliveries (hồ sơ giao nhận)
 * và gps_points (các điểm GPS mô phỏng trên đường lấy/trả đồ).
 */
@Repository
public class DeliveryRepository {
    private final Db db;

    public DeliveryRepository(Db db) {
        this.db = db;
        db.jdbc().execute("""
            CREATE TABLE IF NOT EXISTS deliveries (
                order_id       TEXT PRIMARY KEY,
                branch_id      TEXT NOT NULL,
                pickup_address TEXT NOT NULL,
                return_address TEXT NOT NULL,
                courier_id     TEXT,                -- NULL khi chưa phân công
                status         TEXT NOT NULL        -- PENDING / ASSIGNED / PICKED_UP / DELIVERED
            )""");
        db.jdbc().execute("""
            CREATE TABLE IF NOT EXISTS gps_points (
                order_id  TEXT NOT NULL REFERENCES deliveries(order_id),
                seq       INTEGER NOT NULL,
                latitude  REAL NOT NULL,
                longitude REAL NOT NULL,
                time      TEXT NOT NULL,
                PRIMARY KEY (order_id, seq)
            )""");
    }

    public Delivery save(Delivery d) {
        db.inTransaction(() -> {
            db.jdbc().update("""
                INSERT INTO deliveries (order_id, branch_id, pickup_address, return_address, courier_id, status)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (order_id) DO UPDATE SET courier_id = excluded.courier_id, status = excluded.status""",
                d.orderId(), d.branchId(), d.pickupAddress(), d.returnAddress(), d.courierId(), d.status().name());
            db.jdbc().update("DELETE FROM gps_points WHERE order_id = ?", d.orderId());
            int seq = 0;
            for (GpsPoint g : d.track()) {
                db.jdbc().update("INSERT INTO gps_points (order_id, seq, latitude, longitude, time) VALUES (?, ?, ?, ?, ?)",
                    d.orderId(), ++seq, g.latitude(), g.longitude(), Db.time(g.time()));
            }
        });
        return d;
    }

    public Optional<Delivery> findByOrderId(String orderId) {
        return db.jdbc().query("SELECT * FROM deliveries WHERE order_id = ?", this::map, orderId).stream().findFirst();
    }

    public List<Delivery> findAll() {
        return db.jdbc().query("SELECT * FROM deliveries ORDER BY order_id", this::map);
    }

    private Delivery map(ResultSet rs, int row) throws SQLException {
        String orderId = rs.getString("order_id");
        List<GpsPoint> track = db.jdbc().query("SELECT * FROM gps_points WHERE order_id = ? ORDER BY seq",
            (g, i) -> new GpsPoint(g.getDouble("latitude"), g.getDouble("longitude"), Db.time(g.getString("time"))), orderId);
        return Delivery.restore(orderId, rs.getString("branch_id"), rs.getString("pickup_address"),
            rs.getString("return_address"), rs.getString("courier_id"), DeliveryStatus.valueOf(rs.getString("status")), track);
    }
}
