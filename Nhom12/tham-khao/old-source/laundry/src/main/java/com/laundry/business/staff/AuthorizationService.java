package com.laundry.business.staff;

import com.laundry.common.AccessDeniedException;

/** Kiểm tra quyền theo ma trận AccessPolicy (NFR02). */
public class AuthorizationService {

    public void require(Employee actor, ModuleId module, AccessLevel needed) {
        if (actor == null) {
            throw new AccessDeniedException("Chưa đăng nhập.");
        }
        AccessLevel has = AccessPolicy.levelOf(actor.role(), module);
        if (has.ordinal() < needed.ordinal()) {
            throw new AccessDeniedException(String.format(
                "%s không có quyền %s trên module %s (%s).",
                actor.role().label(), needed == AccessLevel.MANAGE ? "thao tác" : "xem",
                module.name(), module.label()));
        }
    }
}
