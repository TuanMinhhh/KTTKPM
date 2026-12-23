package com.laundry.common.db;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Tạo CSDL riêng cho service đang chạy. Đường dẫn file lấy từ cấu hình
 * laundry.db.file trong application.yml của từng service (mặc định data/&lt;tên service&gt;.db).
 */
@Configuration
public class DbConfig {

    @Bean
    public Db db(@Value("${laundry.db.file:data/${spring.application.name}.db}") String file) {
        return Db.file(file);
    }

    /** Khai báo DataSource để Spring Boot không tự tạo thêm một DataSource khác. */
    @Bean
    public DataSource dataSource(Db db) {
        return db.dataSource();
    }
}
