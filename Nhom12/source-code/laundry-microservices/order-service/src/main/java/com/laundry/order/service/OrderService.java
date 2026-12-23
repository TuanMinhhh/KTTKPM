package com.laundry.order.service;

import com.laundry.common.BusinessException;
import com.laundry.common.IdGenerator;
import com.laundry.common.NotFoundException;
import com.laundry.common.security.AccessLevel;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.ModuleId;
import com.laundry.order.client.BranchClient;
import com.laundry.order.client.CatalogClient;
import com.laundry.order.domain.Order;
import com.laundry.order.domain.OrderBuilder;
import com.laundry.order.repository.OrderRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/** M03: tạo và tra cứu đơn hàng. */
@Service
public class OrderService {
    private final OrderRepository repo;
    private final AuthorizationService auth;
    private final CustomerService customers;
    private final BranchClient branches;
    private final CatalogClient catalog;

    public OrderService(OrderRepository repo, AuthorizationService auth, CustomerService customers,
                        BranchClient branches, CatalogClient catalog) {
        this.repo = repo;
        this.auth = auth;
        this.customers = customers;
        this.branches = branches;
        this.catalog = catalog;
    }

    /** Builder mới, đã nối sẵn với catalog-service để lấy giá. Kiểm tra quyền trước khi gọi sang service khác. */
    public OrderBuilder newOrder(CurrentUser actor) {
        auth.require(actor, ModuleId.M03, AccessLevel.MANAGE);
        return OrderBuilder.forCatalog(catalog);
    }

    /** Tạo đơn: kiểm tra quyền, quy tắc, khách hàng, chi nhánh (QĐ04) rồi mới cấp mã và lưu. */
    public Order create(CurrentUser actor, OrderBuilder builder) {
        auth.require(actor, ModuleId.M03, AccessLevel.MANAGE);
        Order draft = builder.receivedBy(actor.id()).build();
        customers.get(draft.customerId());
        BranchClient.Branch branch = branches.get(draft.branchId());
        if (!branch.active()) {
            throw new BusinessException("Chi nhánh " + branch.name() + " đang ngừng hoạt động (QĐ04).");
        }
        return repo.save(draft.withId(IdGenerator.next("DH")));
    }

    /** Hủy đơn vừa tạo khi bước khởi tạo xử lý ở service khác thất bại (bù trừ). */
    public void discard(String orderId) {
        repo.delete(orderId);
    }

    // ----- Tra cứu cho người dùng (cần quyền xem M03) -----
    public List<Order> all(CurrentUser actor) {
        auth.require(actor, ModuleId.M03, AccessLevel.VIEW);
        return repo.findAll();
    }

    public Order get(CurrentUser actor, String id) {
        auth.require(actor, ModuleId.M03, AccessLevel.VIEW);
        return get(id);
    }

    // ----- Dùng nội bộ trong order-service -----
    public Order get(String id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy đơn hàng " + id));
    }

    public List<Order> all() {
        return repo.findAll();
    }

    public List<Order> byBranch(String branchId) {
        return repo.findAll().stream().filter(o -> o.branchId().equals(branchId)).toList();
    }

    public List<Order> byCustomer(String customerId) {
        return repo.findAll().stream().filter(o -> o.customerId().equals(customerId)).toList();
    }
}
