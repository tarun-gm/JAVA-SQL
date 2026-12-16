
package com.fleetflow.dao;

import java.sql.SQLException;
import java.util.List;
import com.fleetflow.entity.Customer;

public class CustomerService implements ICustomerService {

    private final CustomerDAO customerDAO;

    public CustomerService() {
        this.customerDAO = new CustomerDAO();
    }

    @Override
    public Customer getCustomerById(int customerId) {
        try {
            Customer customer = customerDAO.getCustomerById(customerId);
            if (customer == null) {
                throw new RuntimeException("Customer not found.");
            }
            return customer;
        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving customer.", e);
        }
    }

    @Override
    public List<Customer> getAllCustomers() {
        try {
            return customerDAO.getAllCustomers();
        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving customers.", e);
        }
    }

    @Override
    public void addCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }
        try {
            customerDAO.addCustomer(customer);
        } catch (SQLException e) {
            throw new RuntimeException("Error adding customer.", e);
        }
    }

    @Override
    public void updateCustomer(Customer customer) {
        if (customer == null || customer.getCustomerID() <= 0) {
            throw new IllegalArgumentException("Invalid customer details.");
        }
        try {
            customerDAO.updateCustomer(customer);
        } catch (SQLException e) {
            throw new RuntimeException("Error updating customer.", e);
        }
    }

    @Override
    public void deleteCustomer(int customerId) {
        if (customerId <= 0) {
            throw new IllegalArgumentException("Invalid customer ID.");
        }
        try {
            customerDAO.deleteCustomer(customerId);
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting customer.", e);
        }
    }

    @Override
    public boolean validateLicense(int customerId) {
        if (customerId <= 0) {
            throw new IllegalArgumentException("Invalid customer ID.");
        }
        try {
            return customerDAO.validateLicense(customerId);
        } catch (SQLException e) {
            throw new RuntimeException("Error validating customer license.", e);
        }
    }
}
