
package com.fleetflow.dao;

import com.fleetflow.util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MaintenanceLogDAO {

    public boolean addMaintenanceLog(int vehicleID, LocalDate serviceDate,
                                     String description, double cost) {
        String sql = "INSERT INTO MaintenanceLog (VehicleID, ServiceDate, Description, Cost) VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, vehicleID);
            ps.setDate(2, Date.valueOf(serviceDate));
            ps.setString(3, description);
            ps.setDouble(4, cost);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String> getAllMaintenanceLogs() {
        List<String> logs = new ArrayList<>();
        String sql = "SELECT * FROM MaintenanceLog";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                logs.add(
                    "LogID=" + rs.getInt("LogID")
                    + ", VehicleID=" + rs.getInt("VehicleID")
                    + ", ServiceDate=" + rs.getDate("ServiceDate")
                    + ", Description=" + rs.getString("Description")
                    + ", Cost=" + rs.getBigDecimal("Cost")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return logs;
    }

    public String getMaintenanceLogById(int logID) {
        String sql = "SELECT * FROM MaintenanceLog WHERE LogID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, logID);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return "LogID=" + rs.getInt("LogID")
                            + ", VehicleID=" + rs.getInt("VehicleID")
                            + ", ServiceDate=" + rs.getDate("ServiceDate")
                            + ", Description=" + rs.getString("Description")
                            + ", Cost=" + rs.getBigDecimal("Cost");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean updateMaintenanceLog(int logID, int vehicleID,
                                        LocalDate serviceDate,
                                        String description, double cost) {
        String sql = "UPDATE MaintenanceLog SET VehicleID = ?, ServiceDate = ?, Description = ?, Cost = ? WHERE LogID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, vehicleID);
            ps.setDate(2, Date.valueOf(serviceDate));
            ps.setString(3, description);
            ps.setDouble(4, cost);
            ps.setInt(5, logID);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteMaintenanceLog(int logID) {
        String sql = "DELETE FROM MaintenanceLog WHERE LogID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, logID);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
