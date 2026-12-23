package com.laundry.processing.domain;

import java.util.List;

/** Giao diện nguồn dữ liệu GPS. Bản demo dùng bộ mô phỏng ở tầng tích hợp. */
public interface GpsProvider {
    List<GpsPoint> simulateRoute(String fromPlace, String toPlace, int steps);
}
