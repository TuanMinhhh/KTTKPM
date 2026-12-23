package com.laundry.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.laundry.common.security.AccessLevel;
import com.laundry.common.security.AccessPolicy;
import com.laundry.common.security.ModuleId;
import com.laundry.common.security.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CommonPatternTest {

    @Test
    @DisplayName("TC01 - Singleton: getInstance() luôn trả về cùng một đối tượng")
    void tc01_singleton() {
        SystemConfig a = SystemConfig.getInstance();
        SystemConfig b = SystemConfig.getInstance();
        assertSame(a, b);
        a.setSmsEnabled(false);
        assertFalse(b.isSmsEnabled());
        a.resetDefaults();
    }

    @Test
    @DisplayName("TC25 - Phân quyền: ma trận AccessPolicy khớp Bảng 2.5 (11 thao tác, 13 xem, 26 không)")
    void tc25_accessMatrix() {
        int manage = 0;
        int view = 0;
        int none = 0;
        for (Role r : Role.values()) {
            for (ModuleId m : ModuleId.values()) {
                switch (AccessPolicy.levelOf(r, m)) {
                    case MANAGE -> manage++;
                    case VIEW -> view++;
                    default -> none++;
                }
            }
        }
        assertEquals(11, manage);
        assertEquals(13, view);
        assertEquals(26, none);
        assertEquals(AccessLevel.MANAGE, AccessPolicy.levelOf(Role.RECEPTION, ModuleId.M03));
        assertEquals(AccessLevel.VIEW, AccessPolicy.levelOf(Role.PROCESSOR, ModuleId.M03));
        assertEquals(AccessLevel.NONE, AccessPolicy.levelOf(Role.WAREHOUSE, ModuleId.M03));
        assertEquals(AccessLevel.MANAGE, AccessPolicy.levelOf(Role.WAREHOUSE, ModuleId.M09));
        assertEquals(AccessLevel.NONE, AccessPolicy.levelOf(Role.COURIER, ModuleId.M10));
    }
}
