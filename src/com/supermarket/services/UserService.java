package com.supermarket.services;

import com.supermarket.models.Admin;
import com.supermarket.models.Customer;
import com.supermarket.models.User;
import com.supermarket.repositories.UserRepository;

public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Admin addAdmin(String email, String password) {
        if (userRepository.findByEmail(email) != null) {
            throw new IllegalArgumentException("Email already exists.");
        }
        Admin admin = new Admin(email, password);
        userRepository.save(admin);
        return admin;
    }

    public Customer addCustomer(String email, String password) {
        if (userRepository.findByEmail(email) != null) {
            throw new IllegalArgumentException("Email already exists.");
        }
        Customer customer = new Customer(email, password);
        userRepository.save(customer);
        return customer;
    }

    public boolean increaseCustomerCredit(String customerId, double amount) {
        User user = userRepository.findById(customerId);
        if (user instanceof Customer) {
            Customer customer = (Customer) user;
            customer.addCredit(amount);
            return true;
        }
        return false;
    }
    
    public User getUserById(String id) {
        return userRepository.findById(id);
    }
}
