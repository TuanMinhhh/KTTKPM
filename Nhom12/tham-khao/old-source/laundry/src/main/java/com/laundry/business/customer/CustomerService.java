package com.laundry.business.customer;

import com.laundry.business.staff.AccessLevel;
import com.laundry.business.staff.AuthorizationService;
import com.laundry.business.staff.Employee;
import com.laundry.business.staff.ModuleId;
import com.laundry.common.BusinessException;
import com.laundry.common.IdGenerator;
import java.util.List;

/** Module M02: thêm, sửa, tìm kiếm khách hàng. */
public class CustomerService implements CustomerApi {
    private final CustomerRepository repo;
    private final AuthorizationService auth;

    public CustomerService(CustomerRepository repo, AuthorizationService auth) {
        this.repo = repo;
        this.auth = auth;
    }

    public Customer create(Employee actor, String name, String phone, String address) {
        auth.require(actor, ModuleId.M02, AccessLevel.MANAGE);
        if (name == null || name.isBlank() || phone == null || phone.isBlank()) {
            throw new BusinessException("Họ tên và số điện thoại khách hàng là bắt buộc.");
        }
        if (repo.findByPhone(phone).isPresent()) {
            throw new BusinessException("Số điện thoại " + phone + " đã thuộc về một khách hàng khác.");
        }
        return repo.save(new Customer(IdGenerator.next("KH"), name.trim(), phone.trim(), address));
    }

    public Customer update(Employee actor, String id, String name, String phone, String address) {
        auth.require(actor, ModuleId.M02, AccessLevel.MANAGE);
        get(id);
        return repo.save(new Customer(id, name, phone, address));
    }

    /** Tìm theo một phần tên hoặc số điện thoại. */
    public List<Customer> search(String keyword) {
        String k = keyword.toLowerCase();
        return repo.findAll().stream()
            .filter(c -> c.name().toLowerCase().contains(k) || c.phone().contains(k))
            .toList();
    }

    @Override
    public Customer get(String id) {
        return repo.findById(id).orElseThrow(() -> new BusinessException("Không tìm thấy khách hàng " + id));
    }
}
