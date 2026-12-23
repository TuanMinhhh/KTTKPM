package com.laundry.data;

import com.laundry.business.branch.InventoryRepository;
import com.laundry.business.branch.Material;
import com.laundry.business.branch.StockItem;
import com.laundry.business.branch.StockMovement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryInventoryRepository implements InventoryRepository {
    private final Map<String, Material> materials = new LinkedHashMap<>();
    private final Map<String, StockItem> stocks = new LinkedHashMap<>();
    private final List<StockMovement> movements = new ArrayList<>();

    private static String key(String branchId, String materialId) { return branchId + "|" + materialId; }

    @Override public Material saveMaterial(Material m) { materials.put(m.id(), m); return m; }
    @Override public Optional<Material> findMaterial(String id) { return Optional.ofNullable(materials.get(id)); }
    @Override public List<Material> allMaterials() { return new ArrayList<>(materials.values()); }
    @Override public StockItem saveStock(StockItem s) { stocks.put(key(s.branchId(), s.materialId()), s); return s; }
    @Override public Optional<StockItem> findStock(String branchId, String materialId) {
        return Optional.ofNullable(stocks.get(key(branchId, materialId)));
    }
    @Override public List<StockItem> stockOfBranch(String branchId) {
        return stocks.values().stream().filter(s -> s.branchId().equals(branchId)).toList();
    }
    @Override public StockMovement saveMovement(StockMovement m) { movements.add(m); return m; }
    @Override public List<StockMovement> movementsOfBranch(String branchId) {
        return movements.stream().filter(m -> m.branchId().equals(branchId)).toList();
    }
}
