
package com.fleetflow.dao;

import com.fleetflow.entity.Branch;
import java.sql.SQLException;
import java.util.List;

public class BranchService implements IBranchService {

    private final BranchDAO branchDAO;

    public BranchService() {
        branchDAO = new BranchDAO();
    }

    @Override
    public Branch getBranchById(int branchId) {
        try {
            Branch branch = branchDAO.getBranchById(branchId);

            if (branch == null) {
                throw new RuntimeException("Branch not found: " + branchId);
            }

            return branch;
        } catch (SQLException e) {
            throw new RuntimeException("Unable to retrieve branch.", e);
        }
    }

    @Override
    public List<Branch> getAllBranches() {
        try {
            return branchDAO.getAllBranches();
        } catch (SQLException e) {
            throw new RuntimeException("Unable to retrieve branches.", e);
        }
    }

    @Override
    public void addBranch(Branch branch) {
        try {
            if (branch == null || branch.getBranchName() == null
                    || branch.getBranchName().isBlank()) {
                throw new IllegalArgumentException("Branch name is required.");
            }

            if (!branchDAO.addBranch(branch)) {
                throw new RuntimeException("Branch insertion failed.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to add branch.", e);
        }
    }

    @Override
    public void updateBranch(Branch branch) {
        try {
            if (branch == null || branch.getBranchID() <= 0) {
                throw new IllegalArgumentException("Valid branch is required.");
            }

            if (!branchDAO.updateBranch(branch)) {
                throw new RuntimeException("Branch not found: " + branch.getBranchID());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to update branch.", e);
        }
    }

    @Override
    public void deleteBranch(int branchId) {
        try {
            if (!branchDAO.deleteBranch(branchId)) {
                throw new RuntimeException("Branch not found: " + branchId);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to delete branch.", e);
        }
    }
}
