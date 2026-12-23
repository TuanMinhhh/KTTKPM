package com.laundry.staff;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.laundry.common.AccessDeniedException;
import com.laundry.common.BusinessException;
import com.laundry.common.UnauthenticatedException;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.Role;
import com.laundry.staff.domain.Employee;
import com.laundry.staff.repository.SqliteEmployeeRepository;
import com.laundry.common.db.Db;
import com.laundry.staff.service.StaffService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StaffServiceTest {
    private final StaffService staff = new StaffService(new SqliteEmployeeRepository(Db.memory()), new AuthorizationService());

    @Test
    @DisplayName("Đăng nhập đúng/sai mật khẩu; chỉ quản trị viên được tạo nhân viên")
    void loginAndRegister() {
        Employee e = staff.register(CurrentUser.SYSTEM, "Lễ Tân", Role.RECEPTION, "CN001", "lt", "123");
        assertEquals(Role.RECEPTION, staff.login("lt", "123").role());
        assertThrows(UnauthenticatedException.class, () -> staff.login("lt", "sai"));
        CurrentUser reception = CurrentUser.of(e.id(), Role.RECEPTION);
        assertThrows(AccessDeniedException.class,
            () -> staff.register(reception, "X", Role.COURIER, "CN001", "x", "1"));
        assertThrows(BusinessException.class,
            () -> staff.register(CurrentUser.SYSTEM, "Trùng", Role.COURIER, "CN001", "lt", "1"));
        assertThrows(BusinessException.class,
            () -> staff.register(CurrentUser.SYSTEM, "Trùng có dấu cách", Role.COURIER, "CN001", " lt ", "1"));
    }
}
