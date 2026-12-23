package com.laundry.business.customer;

/** Giao diện công khai của M02 cho các module khác. */
public interface CustomerApi {
    Customer get(String id);
}
