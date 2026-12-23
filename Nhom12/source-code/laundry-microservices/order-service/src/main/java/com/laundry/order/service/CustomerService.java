package com.laundry.order.service;

import com.laundry.common.BusinessException;
import com.laundry.common.IdGenerator;
import com.laundry.common.NotFoundException;
import com.laundry.common.security.AccessLevel;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.ModuleId;
import com.laundry.order.domain.Customer;
import com.laundry.order.repository.CustomerRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/** M02: thêm, sửa, tìm kiếm khách hàng. */
@Service
public class CustomerService {
    private final CustomerRepository repo;
    private final AuthorizationService auth;

    public CustomerService(CustomerRepository repo, AuthorizationService auth) {
        this.repo = repo;
        this.auth = auth;
    }

    /** synchronized: kiểm tra trùng số điện thoại và lưu phải là một bước không bị chen ngang. */
    public synchronized Customer create(CurrentUser actor, String name, String phone, String address) {
        auth.require(actor, ModuleId.M02, AccessLevel.MANAGE);
        validate(name, phone);
        if (repo.findByPhone(phone.trim()).isPresent()) {
            throw new BusinessException("Số điện thoại " + phone.trim() + " đã thuộc về một khách hàng khác.");
        }
        return repo.save(new Customer(IdGenerator.next("KH"), name.trim(), phone.trim(), address));
    }

    public synchronized Customer update(CurrentUser actor, String id, String name, String phone, String address) {
        auth.require(actor, ModuleId.M02, AccessLevel.MANAGE);
        get(id);
        validate(name, phone);
        repo.findByPhone(phone.trim()).filter(c -> !c.id().equals(id)).ifPresent(c -> {
            throw new BusinessException("Số điện thoại " + phone.trim() + " đã thuộc về một khách hàng khác.");
        });
        return repo.save(new Customer(id, name.trim(), phone.trim(), address));
    }

    /** Tìm theo một phần tên hoặc số điện thoại; từ khóa rỗng trả về tất cả. */
    public List<Customer> search(CurrentUser actor, String keyword) {
        auth.require(actor, ModuleId.M02, AccessLevel.VIEW);
        if (keyword == null || keyword.isBlank()) {
            return repo.findAll();
        }
        String k = keyword.trim().toLowerCase();
        return repo.findAll().stream()
            .filter(c -> c.name().toLowerCase().contains(k) || c.phone().contains(k))
            .toList();
    }

    public Customer get(CurrentUser actor, String id) {
        auth.require(actor, ModuleId.M02, AccessLevel.VIEW);
        return get(id);
    }

    /** Dùng nội bộ trong order-service (tạo đơn, chi tiết đơn). */
    public Customer get(String id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy khách hàng " + id));
    }

    private static void validate(String name, String phone) {
        if (name == null || name.isBlank() || phone == null || phone.isBlank()) {
            throw new BusinessException("Họ tên và số điện thoại khách hàng là bắt buộc.");
        }
        if (!phone.trim().matches("0\\d{9}")) {
            throw new BusinessException("Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0.");
        }
    }
}
