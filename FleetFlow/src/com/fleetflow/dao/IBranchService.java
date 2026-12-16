
package com.fleetflow.dao;

import java.util.List;
import com.fleetflow.entity.Branch;

public interface IBranchService {

    Branch getBranchById(int branchId);

    List<Branch> getAllBranches();

    void addBranch(Branch branch);

    void updateBranch(Branch branch);

    void deleteBranch(int branchId);
}
