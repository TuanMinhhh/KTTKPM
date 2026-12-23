package com.laundry.business.payment;

public record PaymentResult(boolean success, String reference, String message) {}
