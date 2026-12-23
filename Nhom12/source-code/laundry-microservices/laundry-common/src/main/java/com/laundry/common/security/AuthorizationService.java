package com.laundry.common.security;

import com.laundry.common.AccessDeniedException;
import com.laundry.common.UnauthenticatedException;
import org.springframework.stereotype.Component;

/** Kiểm tra quyền theo ma trận AccessPolicy (NFR02). Mỗi service tự kiểm tra trước khi thao tác. */
@Component
public class AuthorizationService {

    public void require(CurrentUser actor, ModuleId module, AccessLevel needed) {
        if (actor == null || actor.role() == null) {
            throw new UnauthenticatedException("Chưa đăng nhập.");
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
