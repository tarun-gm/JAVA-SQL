
package com.fleetflow.dao;

import java.util.List;
import com.fleetflow.entity.MaintenanceLog;

public interface IMaintenanceLogService {

    MaintenanceLog getMaintenanceLogById(int logId);

    List<MaintenanceLog> getAllMaintenanceLogs();

    void addMaintenanceLog(MaintenanceLog log);

    void updateMaintenanceLog(MaintenanceLog log);

    void deleteMaintenanceLog(int logId);

    void scheduleMaintenance(int vehicleId);

}
