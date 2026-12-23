package com.laundry.common.security;

import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Cho phép Controller khai báo tham số kiểu CurrentUser; giá trị được đọc từ header X-User-*.
 * Thiếu header (chưa đăng nhập) thì tham số nhận giá trị null và AuthorizationService sẽ từ chối.
 */
@Configuration
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver, WebMvcConfigurer {

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(this);
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.getParameterType().equals(CurrentUser.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mav,
                                  NativeWebRequest request, WebDataBinderFactory binderFactory) {
        String id = request.getHeader(UserHeaders.USER_ID);
        String role = request.getHeader(UserHeaders.USER_ROLE);
        if (id == null || role == null) {
            return null;
        }
        try {
            return new CurrentUser(id, Role.valueOf(role.trim().toUpperCase()), request.getHeader(UserHeaders.USER_BRANCH));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
