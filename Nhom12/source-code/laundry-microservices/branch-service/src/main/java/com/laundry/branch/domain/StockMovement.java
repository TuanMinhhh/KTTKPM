package com.laundry.branch.domain;

import java.time.LocalDateTime;

/** Phiếu nhập (IN) hoặc xuất (OUT) vật tư. */
public record StockMovement(String id, String branchId, String materialId, Type type, int quantity, LocalDateTime time) {
    public enum Type { IN, OUT }
}
