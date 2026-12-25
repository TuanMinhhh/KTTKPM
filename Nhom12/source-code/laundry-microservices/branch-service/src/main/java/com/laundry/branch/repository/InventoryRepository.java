package com.laundry.branch.repository;

import com.laundry.branch.domain.Material;
import com.laundry.branch.domain.StockItem;
import com.laundry.branch.domain.StockVoucher;
import com.laundry.common.IdGenerator;
import com.laundry.common.db.Db;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * Kho dữ liệu vật tư, tồn kho và phiếu nhập/xuất kho của branch-service. Bốn bảng:
 * materials (danh mục vật tư), stock_items (tồn theo chi nhánh),
 * stock_vouchers (phiếu) và stock_voucher_lines (các dòng vật tư của phiếu).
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
            CREATE TABLE IF NOT EXISTS stock_vouchers (
                id         TEXT PRIMARY KEY,      -- PN001 = phiếu nhập, PX001 = phiếu xuất
                branch_id  TEXT NOT NULL,
                type       TEXT NOT NULL,         -- IN = nhập, OUT = xuất
                note       TEXT NOT NULL,         -- lý do lập phiếu
                created_by TEXT NOT NULL,         -- mã nhân viên lập phiếu
                created_at TEXT NOT NULL
            )""");
        db.jdbc().execute("""
            CREATE TABLE IF NOT EXISTS stock_voucher_lines (
                voucher_id    TEXT NOT NULL REFERENCES stock_vouchers(id),
                line_no       INTEGER NOT NULL,
                material_id   TEXT NOT NULL REFERENCES materials(id),
                quantity      INTEGER NOT NULL,
                balance_after INTEGER NOT NULL,   -- số tồn ngay sau khi áp phiếu
                PRIMARY KEY (voucher_id, line_no)
            )""");
        db.jdbc().queryForList("SELECT id FROM materials", String.class).forEach(IdGenerator::seen);
        db.jdbc().queryForList("SELECT id FROM stock_vouchers", String.class).forEach(IdGenerator::seen);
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

    /** Ghi phiếu, các dòng phiếu và số tồn mới trong MỘT giao dịch: hoặc ghi hết, hoặc không ghi gì. */
    public void saveVoucher(StockVoucher v, Collection<StockItem> newStock) {
        db.inTransaction(() -> {
            db.jdbc().update("""
                INSERT INTO stock_vouchers (id, branch_id, type, note, created_by, created_at) VALUES (?, ?, ?, ?, ?, ?)""",
                v.id(), v.branchId(), v.type().name(), v.note(), v.createdBy(), Db.time(v.createdAt()));
            int no = 1;
            for (StockVoucher.Line l : v.lines()) {
                db.jdbc().update("""
                    INSERT INTO stock_voucher_lines (voucher_id, line_no, material_id, quantity, balance_after)
                    VALUES (?, ?, ?, ?, ?)""", v.id(), no++, l.materialId(), l.quantity(), l.balanceAfter());
            }
            newStock.forEach(this::saveStock);
        });
    }

    public Optional<StockVoucher> findVoucher(String id) {
        return loadVouchers("WHERE v.id = ?", id).stream().findFirst();
    }

    /** Phiếu của một chi nhánh, mới nhất trước. */
    public List<StockVoucher> vouchersOfBranch(String branchId) {
        return loadVouchers("WHERE v.branch_id = ?", branchId);
    }

    /** Đọc phiếu kèm các dòng bằng một câu JOIN, rồi gom các dòng về đúng phiếu của nó. */
    private List<StockVoucher> loadVouchers(String where, Object arg) {
        Map<String, StockVoucher> byId = new LinkedHashMap<>();
        db.jdbc().query("""
            SELECT v.*, l.material_id, l.quantity, l.balance_after
            FROM stock_vouchers v JOIN stock_voucher_lines l ON l.voucher_id = v.id
            """ + where + " ORDER BY v.rowid DESC, l.line_no", (ResultSet rs) -> {
            StockVoucher v = byId.computeIfAbsent(rs.getString("id"), id -> {
                try {
                    return new StockVoucher(id, rs.getString("branch_id"), StockVoucher.Type.valueOf(rs.getString("type")),
                        rs.getString("note"), rs.getString("created_by"), Db.time(rs.getString("created_at")), new ArrayList<>());
                } catch (SQLException e) {
                    throw new IllegalStateException(e);
                }
            });
            v.lines().add(new StockVoucher.Line(rs.getString("material_id"), rs.getInt("quantity"), rs.getInt("balance_after")));
        }, arg);
        return byId.values().stream()
            .map(v -> new StockVoucher(v.id(), v.branchId(), v.type(), v.note(), v.createdBy(), v.createdAt(), List.copyOf(v.lines())))
            .toList();
    }

    private Material mapMaterial(ResultSet rs, int row) throws SQLException {
        return new Material(rs.getString("id"), rs.getString("name"), rs.getString("unit"));
    }

    private StockItem mapStock(ResultSet rs, int row) throws SQLException {
        return new StockItem(rs.getString("branch_id"), rs.getString("material_id"),
            rs.getInt("quantity"), rs.getInt("threshold"));
    }
}
