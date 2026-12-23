package com.laundry.processing.integration;

import com.laundry.processing.domain.GpsPoint;
import com.laundry.processing.domain.GpsProvider;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Nguồn GPS giả lập (QĐ03): suy ra tọa độ ổn định từ tên địa điểm (quanh Hà Nội) và nội suy tuyến đường
 * từ điểm đi đến điểm đến. Không gọi dịch vụ bản đồ thật. Thay bằng GPS thật chỉ cần viết lớp khác
 * cài đặt GpsProvider.
 */
@Component
public class SimulatedGpsProvider implements GpsProvider {

    @Override
    public List<GpsPoint> simulateRoute(String fromPlace, String toPlace, int steps) {
        double[] a = coordinate(fromPlace);
        double[] b = coordinate(toPlace);
        int n = Math.max(1, steps);
        LocalDateTime start = LocalDateTime.now();
        List<GpsPoint> points = new ArrayList<>();
        for (int i = 0; i <= n; i++) {
            double t = (double) i / n;
            points.add(new GpsPoint(a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, start.plusMinutes(i * 3L)));
        }
        return points;
    }

    private static double[] coordinate(String place) {
        int h = Math.abs(place.hashCode() % 1_000_000);
        double lat = 20.98 + (h % 1000) / 1000.0 * 0.10;
        double lon = 105.78 + ((h / 1000) % 1000) / 1000.0 * 0.12;
        return new double[] {lat, lon};
    }
}
