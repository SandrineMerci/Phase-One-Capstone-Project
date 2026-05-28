package com.igirepay.lab3;

import com.igirepay.lab2.CustomerDAO;
import java.sql.SQLException;
import com.igirepay.lab1.Customer;

public class AuthService {
    private final CustomerDAO customerDAO = new CustomerDAO();

    public int authenticate(String email, String pin) throws SQLException {
        Customer customer = customerDAO.getCustomerByEmail(email);
        if (customer == null) return -1;
        return customerDAO.validatePin(customer.getId(), pin) ? customer.getId() : -1;
    }

    public void changePin(int customerId, String oldPin, String newPin) throws SQLException {
        if (customerDAO.validatePin(customerId, oldPin)) {
            customerDAO.changePin(customerId, newPin);
        } else {
            throw new RuntimeException("Invalid old PIN");
        }
    }
}