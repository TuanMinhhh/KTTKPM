package com.laundry.branch.service;

import com.laundry.branch.domain.Material;
import com.laundry.branch.domain.StockItem;
import com.laundry.branch.domain.StockMovement;
import com.laundry.branch.repository.InventoryRepository;
import com.laundry.common.BusinessException;
import com.laundry.common.IdGenerator;
import com.laundry.common.NotFoundException;
import com.laundry.common.SystemConfig;
import com.laundry.common.security.AccessLevel;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.ModuleId;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

/** M09 (phần kho): danh mục vật tư, nhập, xuất, tồn và cảnh báo ngưỡng thấp theo chi nhánh (QĐ05). */
@Service
public class InventoryService {
    private final InventoryRepository repo;
    private final AuthorizationService auth;
    private final BranchService branches;

    public InventoryService(InventoryRepository repo, AuthorizationService auth, BranchService branches) {
        this.repo = repo;
        this.auth = auth;
        this.branches = branches;
    }

    /** Một dòng tồn kho để hiển thị trên giao diện. */
    public record StockView(String materialId, String materialName, String unit, int quantity, int threshold, boolean low) {}

    public Material addMaterial(CurrentUser actor, String name, String unit) {
        auth.require(actor, ModuleId.M09, AccessLevel.MANAGE);
        if (name == null || name.isBlank()) {
            throw new BusinessException("Tên vật tư là bắt buộc.");
        }
        return repo.saveMaterial(new Material(IdGenerator.next("VT"), name.trim(), unit));
    }

    public List<Material> materials() {
        return repo.allMaterials();
    }

    public StockItem receive(CurrentUser actor, String branchId, String materialId, int qty) {
        return move(actor, branchId, materialId, qty, StockMovement.Type.IN);
    }

    public StockItem issue(CurrentUser actor, String branchId, String materialId, int qty) {
        return move(actor, branchId, materialId, qty, StockMovement.Type.OUT);
    }

    public void setThreshold(CurrentUser actor, String branchId, String materialId, int threshold) {
        auth.require(actor, ModuleId.M09, AccessLevel.MANAGE);
        StockItem s = stockItem(branchId, materialId);
        s.setThreshold(threshold);
        repo.saveStock(s);
    }

    public int quantityOf(String branchId, String materialId) {
        return repo.findStock(branchId, materialId).map(StockItem::getQuantity).orElse(0);
    }

    /** Vật tư có số lượng tồn thấp hơn ngưỡng (ngưỡng mặc định lấy từ SystemConfig - Singleton). */
    public List<StockItem> lowStock(String branchId) {
        return repo.stockOfBranch(branchId).stream().filter(this::isLow).toList();
    }

    public List<StockView> stockOf(CurrentUser actor, String branchId) {
        auth.require(actor, ModuleId.M09, AccessLevel.VIEW);
        branches.get(branchId);
        return repo.allMaterials().stream().map(m -> {
            StockItem s = repo.findStock(branchId, m.id()).orElseGet(() -> new StockItem(branchId, m.id()));
            return new StockView(m.id(), m.name(), m.unit(), s.getQuantity(), effectiveThreshold(s), isLow(s));
        }).toList();
    }

    public List<StockMovement> movements(CurrentUser actor, String branchId) {
        auth.require(actor, ModuleId.M09, AccessLevel.VIEW);
        return repo.movementsOfBranch(branchId);
    }

    private boolean isLow(StockItem s) {
        return s.getQuantity() < effectiveThreshold(s);
    }

    private int effectiveThreshold(StockItem s) {
        return s.getThreshold() > 0 ? s.getThreshold() : SystemConfig.getInstance().getDefaultLowStockThreshold();
    }

    private synchronized StockItem move(CurrentUser actor, String branchId, String materialId, int qty, StockMovement.Type type) {
        auth.require(actor, ModuleId.M09, AccessLevel.MANAGE);
        if (qty <= 0) {
            throw new BusinessException("Số lượng phải lớn hơn 0.");
        }
        branches.get(branchId);
        repo.findMaterial(materialId).orElseThrow(() -> new NotFoundException("Không tìm thấy vật tư " + materialId));
        StockItem s = stockItem(branchId, materialId);
        if (type == StockMovement.Type.OUT && s.getQuantity() < qty) {
            throw new BusinessException("Không đủ vật tư trong kho (tồn " + s.getQuantity() + ", cần xuất " + qty + ").");
        }
        if (type == StockMovement.Type.IN) {
            s.add(qty);
        } else {
            s.remove(qty);
        }
        repo.saveStock(s);
        repo.saveMovement(new StockMovement(IdGenerator.next("PH"), branchId, materialId, type, qty, LocalDateTime.now()));
        return s;
    }

    private StockItem stockItem(String branchId, String materialId) {
        return repo.findStock(branchId, materialId).orElseGet(() -> new StockItem(branchId, materialId));
    }
}
