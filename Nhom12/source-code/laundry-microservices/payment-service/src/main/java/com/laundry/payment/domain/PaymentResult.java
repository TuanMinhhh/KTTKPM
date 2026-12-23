package com.laundry.payment.domain;

public record PaymentResult(boolean success, String reference, String message) {}
