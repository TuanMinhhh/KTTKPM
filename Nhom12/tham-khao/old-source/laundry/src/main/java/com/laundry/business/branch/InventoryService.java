package com.laundry.business.branch;

import com.laundry.business.staff.AccessLevel;
import com.laundry.business.staff.AuthorizationService;
import com.laundry.business.staff.Employee;
import com.laundry.business.staff.ModuleId;
import com.laundry.common.BusinessException;
import com.laundry.common.IdGenerator;
import com.laundry.common.SystemConfig;
import java.time.LocalDateTime;
import java.util.List;

/** Module M09 (phần kho vật tư): danh mục, nhập, xuất, tồn và cảnh báo ngưỡng thấp theo chi nhánh. */
public class InventoryService {
    private final InventoryRepository repo;
    private final AuthorizationService auth;
    private final BranchApi branches;

    public InventoryService(InventoryRepository repo, AuthorizationService auth, BranchApi branches) {
        this.repo = repo;
        this.auth = auth;
        this.branches = branches;
    }

    public Material addMaterial(Employee actor, String name, String unit) {
        auth.require(actor, ModuleId.M09, AccessLevel.MANAGE);
        return repo.saveMaterial(new Material(IdGenerator.next("VT"), name, unit));
    }

    public StockItem receive(Employee actor, String branchId, String materialId, int qty) {
        return move(actor, branchId, materialId, qty, MovementType.IN);
    }

    public StockItem issue(Employee actor, String branchId, String materialId, int qty) {
        return move(actor, branchId, materialId, qty, MovementType.OUT);
    }

    public void setThreshold(Employee actor, String branchId, String materialId, int threshold) {
        auth.require(actor, ModuleId.M09, AccessLevel.MANAGE);
        StockItem s = stockItem(branchId, materialId);
        s.setThreshold(threshold);
        repo.saveStock(s);
    }

    public int quantityOf(String branchId, String materialId) {
        return repo.findStock(branchId, materialId).map(StockItem::quantity).orElse(0);
    }

    /** Danh sách vật tư có số lượng tồn thấp hơn ngưỡng quy định của chi nhánh. */
    public List<StockItem> lowStock(String branchId) {
        int defaultThreshold = SystemConfig.getInstance().getDefaultLowStockThreshold();
        return repo.stockOfBranch(branchId).stream()
            .filter(s -> s.quantity() < (s.threshold() > 0 ? s.threshold() : defaultThreshold))
            .toList();
    }

    public String materialName(String materialId) {
        return repo.findMaterial(materialId).map(Material::name).orElse(materialId);
    }

    private StockItem move(Employee actor, String branchId, String materialId, int qty, MovementType type) {
        auth.require(actor, ModuleId.M09, AccessLevel.MANAGE);
        if (qty <= 0) {
            throw new BusinessException("Số lượng phải lớn hơn 0.");
        }
        branches.get(branchId);
        repo.findMaterial(materialId).orElseThrow(() -> new BusinessException("Không tìm thấy vật tư " + materialId));
        StockItem s = stockItem(branchId, materialId);
        if (type == MovementType.OUT && s.quantity() < qty) {
            throw new BusinessException("Không đủ vật tư trong kho (tồn " + s.quantity() + ", cần xuất " + qty + ").");
        }
        if (type == MovementType.IN) s.add(qty); else s.remove(qty);
        repo.saveStock(s);
        repo.saveMovement(new StockMovement(IdGenerator.next("PH"), branchId, materialId, type, qty, LocalDateTime.now()));
        return s;
    }

    private StockItem stockItem(String branchId, String materialId) {
        return repo.findStock(branchId, materialId).orElseGet(() -> new StockItem(branchId, materialId));
    }
}
