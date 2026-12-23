package com.laundry.common.db;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import javax.sql.DataSource;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.transaction.support.TransactionTemplate;
import org.sqlite.SQLiteConfig;
import org.sqlite.SQLiteDataSource;

/**
 * Cửa vào cơ sở dữ liệu SQLite của MỘT service (Database per Service).
 * Mỗi service có một file riêng, ví dụ data/order-service.db; không service nào mở file của service khác.
 * Repository dùng {@link #jdbc()} để chạy câu SQL và {@link #inTransaction(Runnable)} khi cần ghi
 * nhiều bảng một lúc (ví dụ đơn hàng + các dòng đơn): hoặc ghi hết, hoặc không ghi gì.
 */
public final class Db {
    private final DataSource dataSource;
    private final JdbcTemplate jdbc;
    private final TransactionTemplate tx;

    private Db(DataSource dataSource) {
        this.dataSource = dataSource;
        this.jdbc = new JdbcTemplate(dataSource);
        this.tx = new TransactionTemplate(new DataSourceTransactionManager(dataSource));
    }

    /** CSDL nằm trong một file (khi chạy thật). Thư mục chứa file được tạo nếu chưa có. */
    public static Db file(String path) {
        Path file = Path.of(path).toAbsolutePath();
        try {
            Files.createDirectories(file.getParent());
        } catch (IOException e) {
            throw new UncheckedIOException("Không tạo được thư mục dữ liệu " + file.getParent(), e);
        }
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        config.setJournalMode(SQLiteConfig.JournalMode.WAL);   // đọc và ghi cùng lúc không chặn nhau
        config.setBusyTimeout(5000);                          // bận thì chờ tối đa 5 giây thay vì báo lỗi
        SQLiteDataSource ds = new SQLiteDataSource(config);
        ds.setUrl("jdbc:sqlite:" + file);
        return new Db(ds);
    }

    /** CSDL nằm trong bộ nhớ, mất khi kết thúc – dùng cho unit test (mỗi test một CSDL sạch). */
    public static Db memory() {
        SingleConnectionDataSource ds = new SingleConnectionDataSource("jdbc:sqlite::memory:", true);
        ds.setAutoCommit(true);
        Db db = new Db(ds);
        db.jdbc.execute("PRAGMA foreign_keys = ON");
        return db;
    }

    public JdbcTemplate jdbc() {
        return jdbc;
    }

    public DataSource dataSource() {
        return dataSource;
    }

    /** Chạy một nhóm lệnh ghi như một giao dịch: lỗi giữa chừng thì hoàn tác toàn bộ. */
    public void inTransaction(Runnable work) {
        tx.executeWithoutResult(status -> work.run());
    }

    // ----- Chuyển đổi kiểu dữ liệu (SQLite lưu thời gian dạng chuỗi ISO, ví dụ 2026-12-23T10:15:30) -----

    public static String time(LocalDateTime t) {
        return t == null ? null : t.toString();
    }

    public static LocalDateTime time(String s) {
        return s == null ? null : LocalDateTime.parse(s);
    }
}
