package com.laundry.staff.repository;

import com.laundry.common.IdGenerator;
import com.laundry.common.db.Db;
import com.laundry.common.security.Role;
import com.laundry.staff.domain.Employee;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * Lưu nhân viên vào SQLite (file data/staff-service.db). Cài đặt interface EmployeeRepository,
 * nên StaffService không biết và không cần biết dữ liệu nằm ở đâu.
 */
@Repository
public class SqliteEmployeeRepository implements EmployeeRepository {
    private final Db db;

    public SqliteEmployeeRepository(Db db) {
        this.db = db;
        db.jdbc().execute("""
            CREATE TABLE IF NOT EXISTS employees (
                id        TEXT PRIMARY KEY,
                name      TEXT NOT NULL,
                role      TEXT NOT NULL,
                branch_id TEXT,
                username  TEXT NOT NULL UNIQUE COLLATE NOCASE,
                password  TEXT NOT NULL
            )""");
        db.jdbc().queryForList("SELECT id FROM employees", String.class).forEach(IdGenerator::seen);
    }

    @Override
    public Employee save(Employee e) {
        db.jdbc().update("""
            INSERT OR REPLACE INTO employees (id, name, role, branch_id, username, password)
            VALUES (?, ?, ?, ?, ?, ?)""",
            e.id(), e.name(), e.role().name(), e.branchId(), e.username(), e.password());
        return e;
    }

    @Override
    public Optional<Employee> findById(String id) {
        return db.jdbc().query("SELECT * FROM employees WHERE id = ?", this::map, id).stream().findFirst();
    }

    @Override
    public Optional<Employee> findByUsername(String username) {
        return db.jdbc().query("SELECT * FROM employees WHERE username = ?", this::map, username).stream().findFirst();
    }

    @Override
    public List<Employee> findAll() {
        return db.jdbc().query("SELECT * FROM employees ORDER BY id", this::map);
    }

    /** Một dòng trong bảng → một đối tượng Employee. */
    private Employee map(ResultSet rs, int row) throws SQLException {
        return new Employee(rs.getString("id"), rs.getString("name"), Role.valueOf(rs.getString("role")),
            rs.getString("branch_id"), rs.getString("username"), rs.getString("password"));
    }
}
