package com.laundry.branch.domain;

/** Số lượng tồn của một vật tư tại một chi nhánh (QĐ05). threshold = 0 nghĩa là dùng ngưỡng mặc định. */
public class StockItem {
    private final String branchId;
    private final String materialId;
    private int quantity;
    private int threshold;

    public StockItem(String branchId, String materialId) {
        this.branchId = branchId;
        this.materialId = materialId;
    }

    /** Dựng lại dòng tồn kho đã lưu trong CSDL. */
    public StockItem(String branchId, String materialId, int quantity, int threshold) {
        this(branchId, materialId);
        this.quantity = quantity;
        this.threshold = threshold;
    }

    public String getBranchId() { return branchId; }
    public String getMaterialId() { return materialId; }
    public int getQuantity() { return quantity; }
    public int getThreshold() { return threshold; }
    public void add(int qty) { quantity += qty; }
    public void remove(int qty) { quantity -= qty; }
    public void setThreshold(int threshold) { this.threshold = threshold; }
}
