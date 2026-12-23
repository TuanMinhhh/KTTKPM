package com.laundry.processing.config;

import com.laundry.processing.domain.OrderStatusPublisher;
import com.laundry.processing.observer.NotificationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Lắp ráp mẫu Observer: đăng ký NotificationListener vào Subject (OrderStatusPublisher). */
@Configuration
public class ObserverConfig {

    @Bean
    public OrderStatusPublisher orderStatusPublisher(NotificationListener notificationListener) {
        OrderStatusPublisher publisher = new OrderStatusPublisher();
        publisher.subscribe(notificationListener);
        return publisher;
    }
}
