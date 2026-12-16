
package com.fleetflow.dao;

import java.util.List;
import com.fleetflow.entity.Vehicle;

public interface IVehicleService {

    Vehicle getVehicleById(int vehicleId);

    List<Vehicle> getAllVehicles();

    void addVehicle(Vehicle vehicleData);

    void updateVehicle(Vehicle vehicleData);

    void deleteVehicle(int vehicleId);

    void markUnavailable(int vehicleId);

    void recordMileage(int vehicleId, int km);
}
