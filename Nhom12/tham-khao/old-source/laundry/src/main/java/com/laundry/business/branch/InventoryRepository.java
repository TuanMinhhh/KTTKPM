package com.laundry.business.branch;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository {
    Material saveMaterial(Material m);
    Optional<Material> findMaterial(String id);
    List<Material> allMaterials();
    StockItem saveStock(StockItem s);
    Optional<StockItem> findStock(String branchId, String materialId);
    List<StockItem> stockOfBranch(String branchId);
    StockMovement saveMovement(StockMovement m);
    List<StockMovement> movementsOfBranch(String branchId);
}
