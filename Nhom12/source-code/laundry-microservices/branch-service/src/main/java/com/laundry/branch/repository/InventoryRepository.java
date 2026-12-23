package com.laundry.branch.repository;

import com.laundry.branch.domain.Material;
import com.laundry.branch.domain.StockItem;
import com.laundry.branch.domain.StockMovement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/** Kho dữ liệu vật tư, tồn kho và phiếu nhập/xuất (in-memory) của branch-service. */
@Repository
public class InventoryRepository {
    private final Map<String, Material> materials = new ConcurrentHashMap<>();
    private final Map<String, StockItem> stock = new ConcurrentHashMap<>();
    private final List<StockMovement> movements = new ArrayList<>();

    public Material saveMaterial(Material m) {
        materials.put(m.id(), m);
        return m;
    }

    public Optional<Material> findMaterial(String id) {
        return Optional.ofNullable(materials.get(id));
    }

    public List<Material> allMaterials() {
        List<Material> list = new ArrayList<>(materials.values());
        list.sort((a, b) -> a.id().compareTo(b.id()));
        return list;
    }

    public StockItem saveStock(StockItem s) {
        stock.put(s.getBranchId() + "|" + s.getMaterialId(), s);
        return s;
    }

    public Optional<StockItem> findStock(String branchId, String materialId) {
        return Optional.ofNullable(stock.get(branchId + "|" + materialId));
    }

    public List<StockItem> stockOfBranch(String branchId) {
        return stock.values().stream().filter(s -> s.getBranchId().equals(branchId))
            .sorted((a, b) -> a.getMaterialId().compareTo(b.getMaterialId())).toList();
    }

    public synchronized StockMovement saveMovement(StockMovement m) {
        movements.add(m);
        return m;
    }

    public synchronized List<StockMovement> movementsOfBranch(String branchId) {
        return movements.stream().filter(m -> m.branchId().equals(branchId)).toList();
    }
}
