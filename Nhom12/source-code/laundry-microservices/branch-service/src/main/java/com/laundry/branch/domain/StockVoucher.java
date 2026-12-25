package com.laundry.branch.domain;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Phiếu nhập kho (IN) hoặc xuất kho (OUT) của một chi nhánh – cách DUY NHẤT để thay đổi số tồn (QĐ05).
 * Một phiếu có nhiều dòng vật tư và được ghi trọn vẹn: chỉ cần một dòng sai thì cả phiếu bị từ chối.
 * Phiếu đã lập không sửa, không xóa; nhập nhầm thì lập phiếu ngược chiều để điều chỉnh,
 * nhờ vậy lịch sử phiếu luôn giải thích được số tồn hiện tại.
 */
public record StockVoucher(String id, String branchId, Type type, String note, String createdBy,
                           LocalDateTime createdAt, List<Line> lines) {

    public enum Type { IN, OUT }

    /** Một dòng của phiếu: vật tư, số lượng và số tồn ngay sau khi áp phiếu (đọc lịch sử như thẻ kho). */
    public record Line(String materialId, int quantity, int balanceAfter) {}

    public boolean contains(String materialId) {
        return lines.stream().anyMatch(l -> l.materialId().equals(materialId));
    }
}
