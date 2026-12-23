package com.laundry.order.repository;

import com.laundry.common.IdGenerator;
import com.laundry.common.db.Db;
import com.laundry.order.domain.Customer;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** Kho dữ liệu khách hàng của order-service (bảng customers trong data/order-service.db). */
@Repository
public class CustomerRepository {
    private final Db db;

    public CustomerRepository(Db db) {
        this.db = db;
        db.jdbc().execute("""
            CREATE TABLE IF NOT EXISTS customers (
                id      TEXT PRIMARY KEY,
                name    TEXT NOT NULL,
                phone   TEXT NOT NULL UNIQUE,
                address TEXT
            )""");
        db.jdbc().queryForList("SELECT id FROM customers", String.class).forEach(IdGenerator::seen);
    }

    public Customer save(Customer c) {
        db.jdbc().update("""
            INSERT INTO customers (id, name, phone, address) VALUES (?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET name = excluded.name, phone = excluded.phone, address = excluded.address""",
            c.id(), c.name(), c.phone(), c.address());
        return c;
    }

    public Optional<Customer> findById(String id) {
        return db.jdbc().query("SELECT * FROM customers WHERE id = ?", this::map, id).stream().findFirst();
    }

    public Optional<Customer> findByPhone(String phone) {
        return db.jdbc().query("SELECT * FROM customers WHERE phone = ?", this::map, phone).stream().findFirst();
    }

    public List<Customer> findAll() {
        return db.jdbc().query("SELECT * FROM customers ORDER BY id", this::map);
    }

    private Customer map(ResultSet rs, int row) throws SQLException {
        return new Customer(rs.getString("id"), rs.getString("name"), rs.getString("phone"), rs.getString("address"));
    }
}
