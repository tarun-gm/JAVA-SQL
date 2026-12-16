
package com.fleetflow.dao;

import java.sql.*;
import java.util.*;
import com.fleetflow.entity.Branch;
import com.fleetflow.util.DBConnection;

public class BranchDAO {

    public boolean addBranch(Branch branch) throws SQLException {
        String sql = "INSERT INTO Branche (BranchName) VALUES (?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, branch.getBranchName());
            return ps.executeUpdate() > 0;
        }
    }

    public Branch getBranchById(int branchID) throws SQLException {
        String sql = "SELECT * FROM Branche WHERE BranchID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, branchID);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Branch(
                        rs.getInt("BranchID"),
                        rs.getString("BranchName")
                    );
                }
            }
        }
        return null;
    }

    public List<Branch> getAllBranches() throws SQLException {
        List<Branch> branches = new ArrayList<>();
        String sql = "SELECT * FROM Branche";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                branches.add(new Branch(
                    rs.getInt("BranchID"),
                    rs.getString("BranchName")
                ));
            }
        }
        return branches;
    }

    public boolean updateBranch(Branch branch) throws SQLException {
        String sql = "UPDATE Branche SET BranchName = ? WHERE BranchID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, branch.getBranchName());
            ps.setInt(2, branch.getBranchID());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteBranch(int branchID) throws SQLException {
        String sql = "DELETE FROM Branche WHERE BranchID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, branchID);
            return ps.executeUpdate() > 0;
        }
    }
}
