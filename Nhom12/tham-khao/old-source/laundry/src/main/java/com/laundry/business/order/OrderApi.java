package com.laundry.business.order;

import java.util.List;

/** Giao diện công khai của M03 cho M04, M05, M06, M10. */
public interface OrderApi {
    Order get(String id);
    List<Order> all();
    List<Order> byBranch(String branchId);
    List<Order> byCustomer(String customerId);
}
