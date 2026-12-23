package com.laundry.business.branch;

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

    public String branchId() { return branchId; }
    public String materialId() { return materialId; }
    public int quantity() { return quantity; }
    public int threshold() { return threshold; }
    public void add(int qty) { quantity += qty; }
    public void remove(int qty) { quantity -= qty; }
    public void setThreshold(int threshold) { this.threshold = threshold; }
}
