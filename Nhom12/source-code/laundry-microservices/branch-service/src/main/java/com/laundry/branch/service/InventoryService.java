package com.laundry.branch.service;

import com.laundry.branch.domain.Material;
import com.laundry.branch.domain.StockItem;
import com.laundry.branch.domain.StockVoucher;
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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * M09 (phần kho): danh mục vật tư, tồn kho theo chi nhánh, cảnh báo ngưỡng thấp (QĐ05)
 * và phiếu nhập/xuất kho – mọi thay đổi số tồn đều phải đi qua một phiếu.
 */
@Service
public class InventoryService {
    static final int MAX_NOTE_LENGTH = 200;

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

    /** Một dòng vật tư người dùng nhập khi lập phiếu. */
    public record LineInput(String materialId, int quantity) {}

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

    /**
     * Lập phiếu nhập/xuất kho. Kiểm tra hết các dòng trước, rồi mới ghi phiếu và số tồn mới
     * trong một giao dịch. Xuất vượt tồn ở bất kỳ dòng nào thì cả phiếu bị từ chối, không dòng nào được ghi.
     */
    public synchronized StockVoucher createVoucher(CurrentUser actor, String branchId, StockVoucher.Type type,
                                                   String note, List<LineInput> lines) {
        auth.require(actor, ModuleId.M09, AccessLevel.MANAGE);
        if (type == null) {
            throw new BusinessException("Phải chọn loại phiếu: nhập kho hoặc xuất kho.");
        }
        if (lines == null || lines.isEmpty()) {
            throw new BusinessException("Phiếu phải có ít nhất một vật tư.");
        }
        String reason = note == null ? "" : note.trim();
        if (reason.length() > MAX_NOTE_LENGTH) {
            throw new BusinessException("Lý do lập phiếu tối đa " + MAX_NOTE_LENGTH + " ký tự.");
        }
        branches.get(branchId);

        Map<String, StockItem> newStock = new LinkedHashMap<>();
        List<StockVoucher.Line> voucherLines = new ArrayList<>();
        List<String> shortages = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (LineInput in : lines) {
            if (in == null || in.materialId() == null || in.materialId().isBlank()) {
                throw new BusinessException("Mỗi dòng của phiếu phải chọn một vật tư.");
            }
            if (in.quantity() <= 0) {
                throw new BusinessException("Số lượng phải lớn hơn 0.");
            }
            Material m = repo.findMaterial(in.materialId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy vật tư " + in.materialId()));
            if (!seen.add(m.id())) {
                throw new BusinessException("Vật tư " + m.name() + " có ở nhiều dòng – hãy gộp lại thành một dòng.");
            }
            StockItem s = stockItem(branchId, m.id());
            if (type == StockVoucher.Type.OUT && s.getQuantity() < in.quantity()) {
                shortages.add(m.name() + " (tồn " + s.getQuantity() + " " + m.unit() + ", cần xuất " + in.quantity() + ")");
                continue;
            }
            if (type == StockVoucher.Type.IN) {
                s.add(in.quantity());
            } else {
                s.remove(in.quantity());
            }
            newStock.put(m.id(), s);
            voucherLines.add(new StockVoucher.Line(m.id(), in.quantity(), s.getQuantity()));
        }
        if (!shortages.isEmpty()) {
            throw new BusinessException("Không đủ vật tư trong kho: " + String.join("; ", shortages) + ". Phiếu chưa được lập.");
        }

        String id = IdGenerator.next(type == StockVoucher.Type.IN ? "PN" : "PX");
        StockVoucher v = new StockVoucher(id, branchId, type, reason, actor.id(), LocalDateTime.now(), List.copyOf(voucherLines));
        repo.saveVoucher(v, newStock.values());
        return v;
    }

    /** Lịch sử phiếu của chi nhánh, mới nhất trước; lọc theo loại phiếu và/hoặc vật tư (null = không lọc). */
    public List<StockVoucher> vouchers(CurrentUser actor, String branchId, StockVoucher.Type type, String materialId) {
        auth.require(actor, ModuleId.M09, AccessLevel.VIEW);
        branches.get(branchId);
        return repo.vouchersOfBranch(branchId).stream()
            .filter(v -> type == null || v.type() == type)
            .filter(v -> materialId == null || materialId.isBlank() || v.contains(materialId))
            .toList();
    }

    public StockVoucher voucher(CurrentUser actor, String branchId, String voucherId) {
        auth.require(actor, ModuleId.M09, AccessLevel.VIEW);
        return repo.findVoucher(voucherId)
            .filter(v -> v.branchId().equals(branchId))
            .orElseThrow(() -> new NotFoundException("Không tìm thấy phiếu " + voucherId + " ở chi nhánh " + branchId));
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

    private boolean isLow(StockItem s) {
        return s.getQuantity() < effectiveThreshold(s);
    }

    private int effectiveThreshold(StockItem s) {
        return s.getThreshold() > 0 ? s.getThreshold() : SystemConfig.getInstance().getDefaultLowStockThreshold();
    }

    private StockItem stockItem(String branchId, String materialId) {
        return repo.findStock(branchId, materialId).orElseGet(() -> new StockItem(branchId, materialId));
    }
}
