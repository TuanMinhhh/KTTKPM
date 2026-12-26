package com.laundry.payment.service;

import com.laundry.common.BusinessException;
import com.laundry.common.security.AccessLevel;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.ModuleId;
import com.laundry.payment.domain.BankGateway;
import com.laundry.payment.domain.Payment;
import com.laundry.payment.domain.PaymentCreator;
import com.laundry.payment.domain.PaymentCreators;
import com.laundry.payment.domain.PaymentMethod;
import com.laundry.payment.domain.PaymentStatus;
import com.laundry.payment.domain.TransferInfo;
import com.laundry.payment.repository.PaymentRepository;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/** M06: thanh toán. Trạng thái thanh toán độc lập với trạng thái xử lý ở processing-service (QĐ07). */
@Service
public class PaymentService {
    private final PaymentRepository repo;
    private final AuthorizationService auth;
    private final Map<PaymentMethod, PaymentCreator> creators = new EnumMap<>(PaymentMethod.class);

    public PaymentService(PaymentRepository repo, AuthorizationService auth, BankGateway bank) {
        this.repo = repo;
        this.auth = auth;
        // Factory Method: mỗi phương thức có một Creator riêng quyết định tạo bộ xử lý nào
        creators.put(PaymentMethod.CASH, new PaymentCreators.Cash());
        creators.put(PaymentMethod.BANK_TRANSFER, new PaymentCreators.BankTransfer(bank));
    }

    /**
     * API nội bộ (Gateway chặn khi gọi từ bên ngoài): số tiền do order-service (Facade) gửi sang,
     * là tổng tiền đã chụp lúc tạo đơn. synchronized để không ghi hai lần "Đã thanh toán" cho một đơn.
     */
    public synchronized Payment pay(CurrentUser actor, String orderId, long amount, PaymentMethod method) {
        requirePayable(actor, orderId, amount);
        if (method == null) {
            throw new BusinessException("Thiếu phương thức thanh toán.");
        }
        Payment p = creators.get(method).pay(orderId, amount);
        // Chỉ lưu giao dịch thành công; chuyển khoản chưa về thì trả kết quả để nhân viên kiểm tra lại sau.
        return p.status() == PaymentStatus.PAID ? repo.save(p) : p;
    }

    /**
     * API nội bộ: thông tin chuyển khoản và nội dung mã QR cho một đơn.
     * Số tiền do order-service (Facade) gửi sang – là tổng tiền đã chụp lúc tạo đơn.
     */
    public TransferInfo transferInfo(CurrentUser actor, String orderId, long amount) {
        requirePayable(actor, orderId, amount);
        return TransferInfo.of(orderId, amount);
    }

    private void requirePayable(CurrentUser actor, String orderId, long amount) {
        auth.require(actor, ModuleId.M06, AccessLevel.MANAGE);
        if (orderId == null || orderId.isBlank()) {
            throw new BusinessException("Thiếu mã đơn hàng.");
        }
        if (amount <= 0) {
            throw new BusinessException("Số tiền thanh toán phải lớn hơn 0.");
        }
        if (statusOf(orderId) == PaymentStatus.PAID) {
            throw new BusinessException("Đơn hàng " + orderId + " đã được thanh toán.");
        }
    }

    public PaymentStatus statusOf(String orderId) {
        boolean paid = repo.findByOrderId(orderId).stream().anyMatch(p -> p.status() == PaymentStatus.PAID);
        return paid ? PaymentStatus.PAID : PaymentStatus.UNPAID;
    }

    public long paidAmount(String orderId) {
        return repo.findByOrderId(orderId).stream()
            .filter(p -> p.status() == PaymentStatus.PAID).mapToLong(Payment::amount).sum();
    }

    public List<Payment> history(String orderId) {
        return repo.findByOrderId(orderId);
    }

    public List<Payment> all(CurrentUser actor) {
        auth.require(actor, ModuleId.M06, AccessLevel.VIEW);
        return repo.findAll();
    }

    public void requireView(CurrentUser actor) {
        auth.require(actor, ModuleId.M06, AccessLevel.VIEW);
    }
}
