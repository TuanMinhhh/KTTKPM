package com.laundry.branch.repository;

import com.laundry.branch.domain.Material;
import com.laundry.branch.domain.StockItem;
import com.laundry.branch.domain.StockMovement;
import com.laundry.common.IdGenerator;
import com.laundry.common.db.Db;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * Kho dữ liệu vật tư, tồn kho và phiếu nhập/xuất của branch-service.
 * Ba bảng: materials (danh mục vật tư), stock_items (tồn theo chi nhánh), stock_movements (phiếu).
 */
@Repository
public class InventoryRepository {
    private final Db db;

    public InventoryRepository(Db db) {
        this.db = db;
        db.jdbc().execute("""
            CREATE TABLE IF NOT EXISTS materials (
                id   TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                unit TEXT
            )""");
        db.jdbc().execute("""
            CREATE TABLE IF NOT EXISTS stock_items (
                branch_id   TEXT NOT NULL,
                material_id TEXT NOT NULL REFERENCES materials(id),
                quantity    INTEGER NOT NULL,
                threshold   INTEGER NOT NULL,     -- 0 = dùng ngưỡng mặc định (QĐ05)
                PRIMARY KEY (branch_id, material_id)
            )""");
        db.jdbc().execute("""
            CREATE TABLE IF NOT EXISTS stock_movements (
                id          TEXT PRIMARY KEY,
                branch_id   TEXT NOT NULL,
                material_id TEXT NOT NULL REFERENCES materials(id),
                type        TEXT NOT NULL,        -- IN = nhập, OUT = xuất
                quantity    INTEGER NOT NULL,
                time        TEXT NOT NULL
            )""");
        db.jdbc().queryForList("SELECT id FROM materials", String.class).forEach(IdGenerator::seen);
        db.jdbc().queryForList("SELECT id FROM stock_movements", String.class).forEach(IdGenerator::seen);
    }

    public Material saveMaterial(Material m) {
        // ON CONFLICT ... DO UPDATE: sửa tại chỗ (INSERT OR REPLACE sẽ xóa dòng cũ, vướng khóa ngoại của stock_items)
        db.jdbc().update("""
            INSERT INTO materials (id, name, unit) VALUES (?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET name = excluded.name, unit = excluded.unit""", m.id(), m.name(), m.unit());
        return m;
    }

    public Optional<Material> findMaterial(String id) {
        return db.jdbc().query("SELECT * FROM materials WHERE id = ?", this::mapMaterial, id).stream().findFirst();
    }

    public List<Material> allMaterials() {
        return db.jdbc().query("SELECT * FROM materials ORDER BY id", this::mapMaterial);
    }

    public StockItem saveStock(StockItem s) {
        db.jdbc().update("""
            INSERT OR REPLACE INTO stock_items (branch_id, material_id, quantity, threshold) VALUES (?, ?, ?, ?)""",
            s.getBranchId(), s.getMaterialId(), s.getQuantity(), s.getThreshold());
        return s;
    }

    public Optional<StockItem> findStock(String branchId, String materialId) {
        return db.jdbc().query("SELECT * FROM stock_items WHERE branch_id = ? AND material_id = ?",
            this::mapStock, branchId, materialId).stream().findFirst();
    }

    public List<StockItem> stockOfBranch(String branchId) {
        return db.jdbc().query("SELECT * FROM stock_items WHERE branch_id = ? ORDER BY material_id", this::mapStock, branchId);
    }

    public StockMovement saveMovement(StockMovement m) {
        db.jdbc().update("""
            INSERT INTO stock_movements (id, branch_id, material_id, type, quantity, time) VALUES (?, ?, ?, ?, ?, ?)""",
            m.id(), m.branchId(), m.materialId(), m.type().name(), m.quantity(), Db.time(m.time()));
        return m;
    }

    public List<StockMovement> movementsOfBranch(String branchId) {
        return db.jdbc().query("SELECT * FROM stock_movements WHERE branch_id = ? ORDER BY rowid", (rs, i) ->
            new StockMovement(rs.getString("id"), rs.getString("branch_id"), rs.getString("material_id"),
                StockMovement.Type.valueOf(rs.getString("type")), rs.getInt("quantity"), Db.time(rs.getString("time"))),
            branchId);
    }

    private Material mapMaterial(ResultSet rs, int row) throws SQLException {
        return new Material(rs.getString("id"), rs.getString("name"), rs.getString("unit"));
    }

    private StockItem mapStock(ResultSet rs, int row) throws SQLException {
        return new StockItem(rs.getString("branch_id"), rs.getString("material_id"),
            rs.getInt("quantity"), rs.getInt("threshold"));
    }
}
