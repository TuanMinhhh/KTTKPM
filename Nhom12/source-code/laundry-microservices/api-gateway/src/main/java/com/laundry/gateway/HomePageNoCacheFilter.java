package com.laundry.gateway;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

/**
 * Trang chủ "/" được Spring trả về qua cơ chế welcome page nên không nhận cấu hình
 * spring.web.resources.cache (chỉ áp cho /index.html, /app.js, /style.css).
 * Bộ lọc này gắn "Cache-Control: no-cache" cho "/" để trình duyệt không dùng giao diện cũ sau khi build lại.
 */
@Component
public class HomePageNoCacheFilter implements WebFilter {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        if ("/".equals(exchange.getRequest().getPath().value())) {
            exchange.getResponse().beforeCommit(() -> {
                exchange.getResponse().getHeaders().set(HttpHeaders.CACHE_CONTROL, CacheControl.noCache().getHeaderValue());
                return Mono.empty();
            });
        }
        return chain.filter(exchange);
    }
}
