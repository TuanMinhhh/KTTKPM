package com.laundry.data;

import com.laundry.business.branch.Branch;
import com.laundry.business.branch.BranchRepository;
import java.util.List;
import java.util.Optional;

public class InMemoryBranchRepository extends InMemoryStore<Branch> implements BranchRepository {
    @Override public Branch save(Branch b) { return put(b.id(), b); }
    @Override public Optional<Branch> findById(String id) { return get(id); }
    @Override public List<Branch> findAll() { return values(); }
}
