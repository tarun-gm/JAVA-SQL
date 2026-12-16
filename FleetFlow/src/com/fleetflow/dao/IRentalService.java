
package com.fleetflow.dao;

import java.util.List;
import com.fleetflow.entity.Rental;

public interface IRentalService {

    Rental getRentalById(int rentalId);

    List<Rental> getAllRentals();

    void createRental(Rental rental);

    void updateRental(Rental rental);

    void deleteRental(int rentalId);

    boolean isRentalOverdue(int rentalId);

    void closeRental(int rentalId);
}
