package com.laundry.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.laundry.common.AccessDeniedException;
import com.laundry.common.db.Db;
import com.laundry.common.BusinessException;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.Role;
import com.laundry.payment.domain.Payment;
import com.laundry.payment.domain.PaymentMethod;
import com.laundry.payment.domain.PaymentStatus;
import com.laundry.payment.domain.TransferInfo;
import com.laundry.payment.integration.BankApiAdapter;
import com.laundry.payment.integration.ExternalBankApi;
import com.laundry.payment.repository.PaymentRepository;
import com.laundry.payment.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PaymentServiceTest {
    private final CurrentUser reception = CurrentUser.of("NV002", Role.RECEPTION);
    private ExternalBankApi bankApi;
    private PaymentService payments;

    @BeforeEach
    void setUp() {
        bankApi = new ExternalBankApi();
        payments = new PaymentService(new PaymentRepository(Db.memory()), new AuthorizationService(), new BankApiAdapter(bankApi));
    }

    @Test
    @DisplayName("TC18 - Factory Method: tiền mặt → Đã thanh toán ngay, mã TM-; chuyển khoản dùng bộ xử lý riêng (hỏi ngân hàng)")
    void tc18_cashAndTransfer() {
        Payment p1 = payments.pay(reception, "DH001", 161_000, PaymentMethod.CASH);
        assertEquals(PaymentStatus.PAID, p1.status());
        assertEquals(161_000L, p1.amount());
        assertTrue(p1.reference().startsWith("TM-"));
        Payment p2 = payments.pay(reception, "DH002", 25_000, PaymentMethod.BANK_TRANSFER);
        assertEquals(PaymentMethod.BANK_TRANSFER, p2.method());
        assertEquals(PaymentStatus.FAILED, p2.status());          // ngân hàng chưa nhận tiền
    }

    @Test
    @DisplayName("TC19 - Adapter: tạo QR đúng số tiền và nội dung; khách chuyển khoản → ngân hàng xác nhận → Đã thanh toán, mã FT...")
    void tc19_transferConfirmed() {
        TransferInfo qr = payments.transferInfo(reception, "DH001", 161_000);
        assertEquals(161_000L, qr.amount());
        assertEquals("GIATUI DH001", qr.content());
        assertTrue(qr.qrData().contains("SOTIEN:161000") && qr.qrData().contains("ND:GIATUI DH001"));
        bankApi.simulateIncoming(TransferInfo.ACCOUNT_NO, 161_000, "giatui dh001 chuyen tien");
        Payment p = payments.pay(reception, "DH001", 161_000, PaymentMethod.BANK_TRANSFER);
        assertEquals(PaymentStatus.PAID, p.status());
        assertTrue(p.reference().startsWith("FT"));
        assertEquals(PaymentStatus.PAID, payments.statusOf("DH001"));
    }

    @Test
    @DisplayName("TC20 - Adapter: ngân hàng chưa nhận / nhận thiếu tiền → đơn vẫn Chưa thanh toán; chuyển đủ thì xác nhận thành công")
    void tc20_transferNotYetReceived() {
        Payment none = payments.pay(reception, "DH001", 161_000, PaymentMethod.BANK_TRANSFER);
        assertEquals(PaymentStatus.FAILED, none.status());
        assertEquals(PaymentStatus.UNPAID, payments.statusOf("DH001"));
        bankApi.simulateIncoming(TransferInfo.ACCOUNT_NO, 100_000, "GIATUI DH001");
        Payment partial = payments.pay(reception, "DH001", 161_000, PaymentMethod.BANK_TRANSFER);
        assertEquals(PaymentStatus.FAILED, partial.status());
        assertTrue(partial.message().contains("còn thiếu"));
        bankApi.simulateIncoming(TransferInfo.ACCOUNT_NO, 61_000, "GIATUI DH001");
        payments.pay(reception, "DH001", 161_000, PaymentMethod.BANK_TRANSFER);
        assertEquals(PaymentStatus.PAID, payments.statusOf("DH001"));
        assertThrows(BusinessException.class, () -> payments.transferInfo(reception, "DH001", 161_000));
    }

    @Test
    @DisplayName("TC22 - QĐ07: thanh toán lại một đơn đã thanh toán bị từ chối")
    void tc22_payTwice() {
        payments.pay(reception, "DH001", 161_000, PaymentMethod.CASH);
        assertThrows(BusinessException.class, () -> payments.pay(reception, "DH001", 161_000, PaymentMethod.CASH));
    }

    @Test
    @DisplayName("Phân quyền: nhân viên xử lý không được thu tiền")
    void processorCannotPay() {
        CurrentUser processor = CurrentUser.of("NV003", Role.PROCESSOR);
        assertThrows(AccessDeniedException.class, () -> payments.pay(processor, "DH001", 1000, PaymentMethod.CASH));
    }
}
