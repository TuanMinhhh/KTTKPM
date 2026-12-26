package com.laundry.gateway;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Chặn các API NỘI BỘ khi bị gọi từ bên ngoài qua Gateway.
 * Những API này chỉ dành cho service gọi service (qua Feign + Eureka, không đi qua Gateway):
 *  - POST /api/processing                      order-service khởi tạo hồ sơ xử lý
 *  - POST /api/payments                        order-service (Facade) gửi số tiền đã chụp của đơn
 *  - POST /api/payments/transfer-info          order-service lấy thông tin chuyển khoản theo số tiền đã chụp
 *  - POST /api/notifications/order-status      processing-service báo đổi trạng thái
 * Nhờ vậy người dùng không thể tự tạo hồ sơ xử lý giả, tự khai số tiền thanh toán hay gửi SMS giả.
 */
@Component
public class InternalApiFilter implements GlobalFilter, Ordered {

    private record Rule(HttpMethod method, String path) {}

    private static final List<Rule> INTERNAL = List.of(
        new Rule(HttpMethod.POST, "/api/processing"),
        new Rule(HttpMethod.POST, "/api/payments"),
        new Rule(HttpMethod.POST, "/api/payments/transfer-info"),
        new Rule(HttpMethod.POST, "/api/notifications/order-status"));

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value().replaceAll("/+$", "");
        HttpMethod method = exchange.getRequest().getMethod();
        boolean internal = INTERNAL.stream().anyMatch(r -> r.method().equals(method) && r.path().equals(path));
        if (!internal) {
            return chain.filter(exchange);
        }
        String json = String.format("{\"status\":403,\"error\":\"Forbidden\",\"message\":\"%s\",\"path\":\"%s\",\"timestamp\":\"%s\"}",
            "Đây là API nội bộ giữa các service, không được gọi từ bên ngoài.", path, LocalDateTime.now());
        exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        return exchange.getResponse().writeWith(Mono.just(
            exchange.getResponse().bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8))));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
