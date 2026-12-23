package com.laundry.common;

/**
 * Mẫu Singleton: cấu hình dùng chung của toàn hệ thống.
 * Chỉ có một thể hiện duy nhất, mọi module lấy qua getInstance().
 */
public final class SystemConfig {
    private static volatile SystemConfig instance;

    private String storeName;
    private int defaultLowStockThreshold;
    private boolean smsEnabled;
    private int gpsSteps;

    private SystemConfig() {
        resetDefaults();
    }

    public static SystemConfig getInstance() {
        SystemConfig local = instance;
        if (local == null) {
            synchronized (SystemConfig.class) {
                local = instance;
                if (local == null) {
                    instance = local = new SystemConfig();
                }
            }
        }
        return local;
    }

    public void resetDefaults() {
        storeName = "Hệ thống giặt ủi Sạch Sẽ";
        defaultLowStockThreshold = 10;
        smsEnabled = true;
        gpsSteps = 5;
    }

    public String getStoreName() { return storeName; }
    public int getDefaultLowStockThreshold() { return defaultLowStockThreshold; }
    public boolean isSmsEnabled() { return smsEnabled; }
    public int getGpsSteps() { return gpsSteps; }
    public void setSmsEnabled(boolean smsEnabled) { this.smsEnabled = smsEnabled; }
    public void setGpsSteps(int gpsSteps) { this.gpsSteps = gpsSteps; }
    public void setDefaultLowStockThreshold(int v) { this.defaultLowStockThreshold = v; }
}
