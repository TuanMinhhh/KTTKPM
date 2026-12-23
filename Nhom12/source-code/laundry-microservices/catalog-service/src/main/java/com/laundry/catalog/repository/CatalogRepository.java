package com.laundry.catalog.repository;

import com.laundry.catalog.domain.BasicService;
import com.laundry.catalog.domain.PricingUnit;
import com.laundry.catalog.domain.ServiceComponent;
import com.laundry.catalog.domain.ServicePackage;
import com.laundry.catalog.domain.ServiceType;
import com.laundry.common.IdGenerator;
import com.laundry.common.db.Db;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * Kho dữ liệu dịch vụ và gói dịch vụ của catalog-service (data/catalog-service.db).
 * Cây Composite được lưu bằng hai bảng:
 *  - catalog_items: mỗi dịch vụ đơn (SERVICE) hoặc gói (PACKAGE) là một dòng;
 *  - package_items: gói nào chứa thành phần nào, theo thứ tự.
 * Gói chỉ lưu MÃ thành phần, không lưu giá: khi đọc ra, giá gói được tính lại từ giá hiện hành
 * của các dịch vụ con – đổi giá dịch vụ đơn thì giá gói đổi theo, giống khi còn lưu trong bộ nhớ.
 */
@Repository
public class CatalogRepository {
    private final Db db;

    public CatalogRepository(Db db) {
        this.db = db;
        db.jdbc().execute("""
            CREATE TABLE IF NOT EXISTS catalog_items (
                id               TEXT PRIMARY KEY,
                kind             TEXT NOT NULL,      -- SERVICE = dịch vụ đơn, PACKAGE = gói
                name             TEXT NOT NULL,
                type             TEXT,               -- chỉ dịch vụ đơn: WASH, DRY, IRON, DRY_CLEAN
                unit             TEXT,               -- chỉ dịch vụ đơn: KG, ITEM
                unit_price       INTEGER,            -- chỉ dịch vụ đơn
                discount_percent INTEGER,            -- chỉ gói
                listed           INTEGER NOT NULL    -- 0 = gói con được nhân bản bên trong gói khác, không hiện ở danh sách
            )""");
        db.jdbc().execute("""
            CREATE TABLE IF NOT EXISTS package_items (
                package_id TEXT NOT NULL REFERENCES catalog_items(id),
                position   INTEGER NOT NULL,
                child_id   TEXT NOT NULL REFERENCES catalog_items(id),
                PRIMARY KEY (package_id, position)
            )""");
        db.jdbc().queryForList("SELECT id FROM catalog_items", String.class).forEach(IdGenerator::seen);
    }

    public ServiceComponent save(ServiceComponent s) {
        db.inTransaction(() -> write(s, true));
        return s;
    }

    public Optional<ServiceComponent> findById(String id) {
        List<Map<String, Object>> rows = db.jdbc().queryForList("SELECT * FROM catalog_items WHERE id = ?", id);
        return rows.isEmpty() ? Optional.empty() : Optional.of(toComponent(rows.get(0)));
    }

    public List<ServiceComponent> findAll() {
        return db.jdbc().queryForList("SELECT id FROM catalog_items WHERE listed = 1 ORDER BY id", String.class)
            .stream().map(id -> findById(id).orElseThrow()).toList();
    }

    // ----- Ghi -----

    private void write(ServiceComponent s, boolean listed) {
        if (s instanceof BasicService b) {
            db.jdbc().update("""
                INSERT INTO catalog_items (id, kind, name, type, unit, unit_price, listed) VALUES (?, 'SERVICE', ?, ?, ?, ?, 1)
                ON CONFLICT (id) DO UPDATE SET name = excluded.name, unit_price = excluded.unit_price""",
                b.id(), b.name(), b.types().iterator().next().name(), b.unit().name(), b.unitPrice());
        } else if (s instanceof ServicePackage p) {
            db.jdbc().update("""
                INSERT INTO catalog_items (id, kind, name, discount_percent, listed) VALUES (?, 'PACKAGE', ?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET name = excluded.name, discount_percent = excluded.discount_percent""",
                p.id(), p.name(), p.discountPercent(), listed ? 1 : 0);
            db.jdbc().update("DELETE FROM package_items WHERE package_id = ?", p.id());
            int position = 0;
            for (ServiceComponent child : p.children()) {
                // Gói con do Prototype nhân bản (mã dạng GD001-copy) chưa có trong CSDL: lưu kèm, ẩn khỏi danh sách
                if (child instanceof ServicePackage && !exists(child.id())) {
                    write(child, false);
                }
                db.jdbc().update("INSERT INTO package_items (package_id, position, child_id) VALUES (?, ?, ?)",
                    p.id(), position++, child.id());
            }
        }
    }

    private boolean exists(String id) {
        Integer n = db.jdbc().queryForObject("SELECT COUNT(*) FROM catalog_items WHERE id = ?", Integer.class, id);
        return n != null && n > 0;
    }

    // ----- Đọc: dựng lại cây Composite -----

    private ServiceComponent toComponent(Map<String, Object> row) {
        String id = (String) row.get("id");
        String name = (String) row.get("name");
        if ("SERVICE".equals(row.get("kind"))) {
            return new BasicService(id, name, ServiceType.valueOf((String) row.get("type")),
                PricingUnit.valueOf((String) row.get("unit")), ((Number) row.get("unit_price")).longValue());
        }
        ServicePackage pkg = new ServicePackage(id, name, ((Number) row.get("discount_percent")).intValue());
        List<String> childIds = db.jdbc().queryForList(
            "SELECT child_id FROM package_items WHERE package_id = ? ORDER BY position", String.class, id);
        for (String childId : childIds) {
            pkg.add(findById(childId).orElseThrow());
        }
        return pkg;
    }
}
