package com.laundry.common.feign;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.laundry.common.RemoteServiceException;
import com.laundry.common.security.UserHeaders;
import com.laundry.common.web.ApiError;
import feign.Request;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import jakarta.servlet.http.HttpServletRequest;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Cấu hình chung cho lời gọi REST giữa các service (OpenFeign):
 *  1. Chuyển tiếp header người dùng (X-User-*) để service được gọi tự kiểm tra quyền.
 *  2. Đọc lỗi JSON (ApiError) của service được gọi và ném lại với đúng thông điệp.
 */
@Configuration
public class FeignSupportConfig {

    /** Tên service đích (ví dụ "catalog-service") – lấy từ @FeignClient, không phải địa chỉ đã phân giải. */
    public static String serviceName(Request request) {
        try {
            return request.requestTemplate().feignTarget().name();
        } catch (RuntimeException e) {
            return "service phụ thuộc";
        }
    }

    @Bean
    public RequestInterceptor forwardUserHeaders() {
        return template -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
                HttpServletRequest req = attrs.getRequest();
                for (String h : new String[] {UserHeaders.USER_ID, UserHeaders.USER_ROLE, UserHeaders.USER_BRANCH}) {
                    String v = req.getHeader(h);
                    if (v != null) {
                        template.header(h, v);
                    }
                }
            }
        };
    }

    @Bean
    public ErrorDecoder errorDecoder(ObjectMapper mapper) {
        return (methodKey, response) -> {
            String service = serviceName(response.request());
            String message = null;
            if (response.body() != null) {
                try (InputStream in = response.body().asInputStream()) {
                    String body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                    message = mapper.readValue(body, ApiError.class).message();
                } catch (Exception ignored) {
                    // phản hồi không phải ApiError (ví dụ load balancer không tìm thấy service)
                }
            }
            if (message == null) {
                message = response.status() == 503
                    ? "Service " + service + " hiện không khả dụng."
                    : "Lỗi khi gọi service " + service + " (HTTP " + response.status() + ").";
            }
            return new RemoteServiceException(response.status(), message);
        };
    }
}
