package com.laundry.business.delivery;

import java.time.LocalDateTime;

public record GpsPoint(double latitude, double longitude, LocalDateTime time) {}
