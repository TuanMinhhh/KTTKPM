package com.laundry.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.ConnectException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Khi service đích đang tắt, Gateway trả về 503 kèm thông điệp dễ hiểu (cùng định dạng lỗi với các service)
 * thay vì lỗi 500 chung chung.
 */
@Component
@Order(-2)
public class GatewayErrorHandler implements ErrorWebExceptionHandler {
    private static final String UNAVAILABLE = " hiện không khả dụng (service đang tắt hoặc chưa đăng ký với Eureka).";
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        Route route = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);
        String target = route != null ? route.getId() : "service";
        HttpStatusCode status;
        String message;
        if (isConnectionProblem(ex)) {
            status = HttpStatus.SERVICE_UNAVAILABLE;
            message = target + UNAVAILABLE;
        } else if (ex instanceof ResponseStatusException rse) {
            status = rse.getStatusCode();
            message = switch (status.value()) {
                case 503 -> target + UNAVAILABLE;
                case 404 -> "Không tìm thấy đường dẫn được yêu cầu.";
                default -> "Yêu cầu không hợp lệ.";
            };
        } else {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            message = "Lỗi tại API Gateway.";
        }
        HttpStatus resolved = HttpStatus.resolve(status.value());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());
        body.put("error", resolved != null ? resolved.getReasonPhrase() : "");
        body.put("message", message);
        body.put("path", exchange.getRequest().getPath().value());
        body.put("timestamp", LocalDateTime.now().toString());
        byte[] bytes;
        try {
            bytes = mapper.writeValueAsBytes(body);
        } catch (Exception e) {
            bytes = "{\"status\":500}".getBytes();
        }
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(bytes)));
    }

    private static boolean isConnectionProblem(Throwable ex) {
        for (Throwable t = ex; t != null; t = t.getCause()) {
            if (t instanceof ConnectException || t.getClass().getName().contains("ConnectException")) {
                return true;
            }
        }
        return false;
    }
}
