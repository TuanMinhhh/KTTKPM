package com.laundry.processing.domain;

import java.time.LocalDateTime;

public record GpsPoint(double latitude, double longitude, LocalDateTime time) {}
