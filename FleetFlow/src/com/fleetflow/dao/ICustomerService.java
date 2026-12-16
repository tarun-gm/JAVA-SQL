
package com.fleetflow.dao;

import java.util.List;
import com.fleetflow.entity.Customer;

public interface ICustomerService {

    Customer getCustomerById(int customerId);

    List<Customer> getAllCustomers();

    void addCustomer(Customer customer);

    void updateCustomer(Customer customer);

    void deleteCustomer(int customerId);

    boolean validateLicense(int customerId);
}
