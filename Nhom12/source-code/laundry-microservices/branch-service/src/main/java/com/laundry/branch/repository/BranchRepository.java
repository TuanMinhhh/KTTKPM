package com.laundry.branch.repository;

import com.laundry.branch.domain.Branch;
import com.laundry.common.IdGenerator;
import com.laundry.common.db.Db;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** Kho dữ liệu chi nhánh của branch-service (bảng branches trong data/branch-service.db). */
@Repository
public class BranchRepository {
    private final Db db;

    public BranchRepository(Db db) {
        this.db = db;
        db.jdbc().execute("""
            CREATE TABLE IF NOT EXISTS branches (
                id      TEXT PRIMARY KEY,
                name    TEXT NOT NULL,
                address TEXT,
                phone   TEXT,
                active  INTEGER NOT NULL          -- 1 = đang hoạt động, 0 = ngừng (QĐ04)
            )""");
        db.jdbc().queryForList("SELECT id FROM branches", String.class).forEach(IdGenerator::seen);
    }

    public Branch save(Branch b) {
        db.jdbc().update("INSERT OR REPLACE INTO branches (id, name, address, phone, active) VALUES (?, ?, ?, ?, ?)",
            b.id(), b.name(), b.address(), b.phone(), b.active() ? 1 : 0);
        return b;
    }

    public Optional<Branch> findById(String id) {
        return db.jdbc().query("SELECT * FROM branches WHERE id = ?", this::map, id).stream().findFirst();
    }

    public List<Branch> findAll() {
        return db.jdbc().query("SELECT * FROM branches ORDER BY id", this::map);
    }

    private Branch map(ResultSet rs, int row) throws SQLException {
        return new Branch(rs.getString("id"), rs.getString("name"), rs.getString("address"),
            rs.getString("phone"), rs.getInt("active") == 1);
    }
}
