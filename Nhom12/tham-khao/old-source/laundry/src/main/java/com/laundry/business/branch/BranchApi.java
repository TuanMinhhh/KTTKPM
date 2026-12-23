package com.laundry.business.branch;

import java.util.List;

/** Giao diện công khai của M09 (phần chi nhánh) cho các module khác. */
public interface BranchApi {
    Branch get(String id);
    List<Branch> all();
}
