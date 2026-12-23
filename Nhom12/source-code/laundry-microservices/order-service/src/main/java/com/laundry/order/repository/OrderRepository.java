package com.laundry.order.repository;

import com.laundry.common.IdGenerator;
import com.laundry.common.db.Db;
import com.laundry.order.domain.Order;
import com.laundry.order.domain.OrderLine;
import com.laundry.order.domain.ReceiveMethod;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * Kho dữ liệu đơn hàng của order-service: bảng orders (thông tin chung) và order_lines (các dòng dịch vụ).
 * order_lines lưu cả đơn giá và thành tiền TẠI LÚC TẠO ĐƠN (QĐ06) – không tham chiếu sang bảng giá
 * của catalog-service, nên đổi giá sau này không ảnh hưởng đơn cũ.
 * Không có bảng trạng thái ở đây: trạng thái xử lý thuộc processing-service, thanh toán thuộc payment-service (QĐ07).
 */
@Repository
public class OrderRepository {
    private final Db db;

    public OrderRepository(Db db) {
        this.db = db;
        db.jdbc().execute("""
            CREATE TABLE IF NOT EXISTS orders (
                id              TEXT PRIMARY KEY,
                customer_id     TEXT NOT NULL REFERENCES customers(id),
                branch_id       TEXT NOT NULL,      -- mã chi nhánh của branch-service (không có khóa ngoại sang CSDL khác)
                receptionist_id TEXT,
                method          TEXT NOT NULL,      -- AT_STORE / HOME_PICKUP (QĐ01)
                total           INTEGER NOT NULL,
                note            TEXT,
                appointment     TEXT,
                pickup_address  TEXT,
                return_address  TEXT,
                created_at      TEXT NOT NULL
            )""");
        db.jdbc().execute("""
            CREATE TABLE IF NOT EXISTS order_lines (
                order_id     TEXT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
                line_no      INTEGER NOT NULL,
                service_id   TEXT NOT NULL,
                service_name TEXT NOT NULL,
                unit         TEXT NOT NULL,
                quantity     REAL NOT NULL,
                unit_price   INTEGER NOT NULL,    -- giá đã chụp lúc tạo đơn (QĐ06)
                amount       INTEGER NOT NULL,
                types        TEXT NOT NULL,       -- ví dụ "WASH,IRON"
                PRIMARY KEY (order_id, line_no)
            )""");
        db.jdbc().queryForList("SELECT id FROM orders", String.class).forEach(IdGenerator::seen);
    }

    /** Ghi đơn và các dòng đơn trong cùng một giao dịch. */
    public Order save(Order o) {
        db.inTransaction(() -> {
            db.jdbc().update("""
                INSERT OR REPLACE INTO orders (id, customer_id, branch_id, receptionist_id, method, total, note,
                    appointment, pickup_address, return_address, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                o.id(), o.customerId(), o.branchId(), o.receptionistId(), o.method().name(), o.total(), o.note(),
                Db.time(o.appointment()), o.pickupAddress(), o.returnAddress(), Db.time(o.createdAt()));
            db.jdbc().update("DELETE FROM order_lines WHERE order_id = ?", o.id());
            int no = 0;
            for (OrderLine l : o.lines()) {
                db.jdbc().update("""
                    INSERT INTO order_lines (order_id, line_no, service_id, service_name, unit, quantity, unit_price, amount, types)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                    o.id(), ++no, l.serviceId(), l.serviceName(), l.unit(), l.quantity(), l.unitPrice(), l.amount(),
                    String.join(",", l.types()));
            }
        });
        return o;
    }

    public Optional<Order> findById(String id) {
        return db.jdbc().query("SELECT * FROM orders WHERE id = ?", this::map, id).stream().findFirst();
    }

    public List<Order> findAll() {
        return db.jdbc().query("SELECT * FROM orders ORDER BY id", this::map);
    }

    /** Bù trừ khi tạo đơn thất bại ở bước sau: xóa đơn (các dòng đơn tự xóa theo nhờ ON DELETE CASCADE). */
    public void delete(String id) {
        db.jdbc().update("DELETE FROM orders WHERE id = ?", id);
    }

    private Order map(ResultSet rs, int row) throws SQLException {
        String id = rs.getString("id");
        List<OrderLine> lines = db.jdbc().query("SELECT * FROM order_lines WHERE order_id = ? ORDER BY line_no",
            (l, i) -> new OrderLine(l.getString("service_id"), l.getString("service_name"), l.getString("unit"),
                l.getDouble("quantity"), l.getLong("unit_price"), l.getLong("amount"),
                l.getString("types").isEmpty() ? List.of() : Arrays.asList(l.getString("types").split(","))),
            id);
        return new Order(id, rs.getString("customer_id"), rs.getString("branch_id"), rs.getString("receptionist_id"),
            ReceiveMethod.valueOf(rs.getString("method")), List.copyOf(lines), rs.getLong("total"), rs.getString("note"),
            Db.time(rs.getString("appointment")), rs.getString("pickup_address"), rs.getString("return_address"),
            Db.time(rs.getString("created_at")));
    }
}
