package com.laundry.business.branch;

import java.util.List;
import java.util.Optional;

public interface BranchRepository {
    Branch save(Branch b);
    Optional<Branch> findById(String id);
    List<Branch> findAll();
}
