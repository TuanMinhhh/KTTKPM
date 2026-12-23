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
import com.laundry.payment.integration.ExternalPayApi;
import com.laundry.payment.integration.PaymentGatewayAdapter;
import com.laundry.payment.repository.PaymentRepository;
import com.laundry.payment.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PaymentServiceTest {
    private final CurrentUser reception = CurrentUser.of("NV002", Role.RECEPTION);
    private ExternalPayApi payApi;
    private PaymentService payments;

    @BeforeEach
    void setUp() {
        payApi = new ExternalPayApi();
        payments = new PaymentService(new PaymentRepository(Db.memory()), new AuthorizationService(), new PaymentGatewayAdapter(payApi));
    }

    @Test
    @DisplayName("TC18 - Factory Method: tiền mặt và chuyển khoản → Đã thanh toán, mã TM-/CK-")
    void tc18_cashAndTransfer() {
        Payment p1 = payments.pay(reception, "DH001", 161_000, PaymentMethod.CASH);
        assertEquals(PaymentStatus.PAID, p1.status());
        assertEquals(161_000L, p1.amount());
        assertTrue(p1.reference().startsWith("TM-"));
        Payment p2 = payments.pay(reception, "DH002", 25_000, PaymentMethod.BANK_TRANSFER);
        assertTrue(p2.reference().startsWith("CK-"));
    }

    @Test
    @DisplayName("TC19 - Adapter: thanh toán trực tuyến qua cổng bên ngoài thành công, mã giao dịch TXN...")
    void tc19_onlineSuccess() {
        Payment p = payments.pay(reception, "DH001", 161_000, PaymentMethod.ONLINE);
        assertEquals(PaymentStatus.PAID, p.status());
        assertTrue(p.reference().startsWith("TXN"));
    }

    @Test
    @DisplayName("TC20 - Adapter: cổng từ chối lần đầu (đơn vẫn Chưa thanh toán), lần hai thành công")
    void tc20_onlineRetry() {
        payApi.setFailNext(true);
        Payment fail = payments.pay(reception, "DH001", 161_000, PaymentMethod.ONLINE);
        assertEquals(PaymentStatus.FAILED, fail.status());
        assertEquals(PaymentStatus.UNPAID, payments.statusOf("DH001"));
        payments.pay(reception, "DH001", 161_000, PaymentMethod.ONLINE);
        assertEquals(PaymentStatus.PAID, payments.statusOf("DH001"));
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
