package com.laundry.business.branch;

import java.time.LocalDateTime;

public record StockMovement(String id, String branchId, String materialId, MovementType type,
                            int quantity, LocalDateTime time) {}
