package com.supermarket.controllers;

import com.supermarket.models.Admin;
import com.supermarket.models.Customer;
import com.supermarket.models.User;
import com.supermarket.services.*;
import com.supermarket.utils.ConsoleUI;

public class MainController {
    private final AuthService authService;
    private final InventoryService inventoryService;
    private final UserService userService;
    private final CartService cartService;
    private final BillingService billingService;
    private final ReportService reportService;

    public MainController(AuthService authService, InventoryService inventoryService, UserService userService, CartService cartService, BillingService billingService, ReportService reportService) {
        this.authService = authService;
        this.inventoryService = inventoryService;
        this.userService = userService;
        this.cartService = cartService;
        this.billingService = billingService;
        this.reportService = reportService;
    }

    public void start() {
        while (true) {
            ConsoleUI.printHeader("Supermarket Billing System");
            System.out.println("1. Login");
            System.out.println("2. Exit");
            
            int choice = ConsoleUI.readInt("Enter choice: ");
            if (choice == 1) {
                AuthController authController = new AuthController(authService);
                User user = authController.login();
                if (user != null) {
                    if (user instanceof Admin) {
                        AdminController adminController = new AdminController(inventoryService, userService, reportService, (Admin) user);
                        adminController.start();
                    } else if (user instanceof Customer) {
                        CustomerController customerController = new CustomerController(inventoryService, cartService, billingService, (Customer) user);
                        customerController.start();
                    }
                }
            } else if (choice == 2) {
                System.out.println("Exiting system. Goodbye!");
                break;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }
}
