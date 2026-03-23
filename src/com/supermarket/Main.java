package com.supermarket;

import com.supermarket.controllers.MainController;
import com.supermarket.models.Customer;
import com.supermarket.models.Product;
import com.supermarket.repositories.BillRepository;
import com.supermarket.repositories.ProductRepository;
import com.supermarket.repositories.TransactionRepository;
import com.supermarket.repositories.UserRepository;
import com.supermarket.services.*;

public class Main {
    public static void main(String[] args) {
        // Initialize Repositories
        UserRepository userRepository = new UserRepository();
        ProductRepository productRepository = new ProductRepository();
        BillRepository billRepository = new BillRepository();
        TransactionRepository transactionRepository = new TransactionRepository();

        // Initialize Services
        AuthService authService = new AuthService(userRepository);
        InventoryService inventoryService = new InventoryService(productRepository);
        UserService userService = new UserService(userRepository);
        CartService cartService = new CartService(inventoryService);
        BillingService billingService = new BillingService(billRepository, transactionRepository, inventoryService);
        ReportService reportService = new ReportService(inventoryService, billRepository, userRepository);

        // Seed Data
        seedData(userService, inventoryService);

        // Start Application
        MainController mainController = new MainController(authService, inventoryService, userService, cartService, billingService, reportService);
        mainController.start();
    }

    private static void seedData(UserService userService, InventoryService inventoryService) {
        System.out.println("Seeding initial data...");

        // 1 Admin
        userService.addAdmin("admin@supermarket.com", "admin123");

        // 2 Customers
        Customer c1 = userService.addCustomer("customer1@test.com", "pass1");
        Customer c2 = userService.addCustomer("customer2@test.com", "pass2");
        
        // Let's add more credits just for easier testing
        c1.addCredit(5000);
        
        // 5 Products
        inventoryService.addProduct("Apple", 50.0, 100);
        inventoryService.addProduct("Banana", 10.0, 150);
        inventoryService.addProduct("Milk", 60.0, 50);
        inventoryService.addProduct("Bread", 30.0, 40);
        inventoryService.addProduct("Eggs", 8.0, 200);

        System.out.println("Data seeding complete.");
        System.out.println("Admin login -> Email: admin@supermarket.com | Password: admin123");
        System.out.println("Customer login -> Email: customer1@test.com | Password: pass1");
    }
}
