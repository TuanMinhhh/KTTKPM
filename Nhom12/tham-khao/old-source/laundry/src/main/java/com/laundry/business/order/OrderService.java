package com.laundry.business.order;

import com.laundry.business.branch.BranchApi;
import com.laundry.business.customer.CustomerApi;
import com.laundry.business.staff.AccessLevel;
import com.laundry.business.staff.AuthorizationService;
import com.laundry.business.staff.Employee;
import com.laundry.business.staff.ModuleId;
import com.laundry.business.staff.StaffApi;
import com.laundry.common.BusinessException;
import java.util.List;

/** Module M03: tạo, tìm kiếm đơn hàng. Phụ thuộc M02, M08, M09 (và M01 qua OrderBuilder). */
public class OrderService implements OrderApi {
    private final OrderRepository repo;
    private final AuthorizationService auth;
    private final CustomerApi customers;
    private final BranchApi branches;
    private final StaffApi staff;

    public OrderService(OrderRepository repo, AuthorizationService auth, CustomerApi customers,
                        BranchApi branches, StaffApi staff) {
        this.repo = repo;
        this.auth = auth;
        this.customers = customers;
        this.branches = branches;
        this.staff = staff;
    }

    public Order create(Employee actor, OrderBuilder builder) {
        auth.require(actor, ModuleId.M03, AccessLevel.MANAGE);
        staff.get(actor.id());
        Order order = builder.receivedBy(actor.id()).build();
        customers.get(order.customerId());
        if (!branches.get(order.branchId()).active()) {
            throw new BusinessException("Chi nhánh " + order.branchId() + " đang ngừng hoạt động (QĐ04).");
        }
        return repo.save(order);
    }

    @Override
    public Order get(String id) {
        return repo.findById(id).orElseThrow(() -> new BusinessException("Không tìm thấy đơn hàng " + id));
    }

    @Override
    public List<Order> all() {
        return repo.findAll();
    }

    @Override
    public List<Order> byBranch(String branchId) {
        return repo.findAll().stream().filter(o -> o.branchId().equals(branchId)).toList();
    }

    @Override
    public List<Order> byCustomer(String customerId) {
        return repo.findAll().stream().filter(o -> o.customerId().equals(customerId)).toList();
    }
}
