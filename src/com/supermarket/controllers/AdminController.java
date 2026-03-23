package com.supermarket.controllers;

import com.supermarket.models.Admin;
import com.supermarket.models.Product;
import com.supermarket.models.User;
import com.supermarket.services.InventoryService;
import com.supermarket.services.ReportService;
import com.supermarket.services.UserService;
import com.supermarket.utils.ConsoleUI;

import java.util.List;
import java.util.Map;

public class AdminController {
    private final InventoryService inventoryService;
    private final UserService userService;
    private final ReportService reportService;
    private final Admin loggedInAdmin;

    public AdminController(InventoryService inventoryService, UserService userService, ReportService reportService, Admin admin) {
        this.inventoryService = inventoryService;
        this.userService = userService;
        this.reportService = reportService;
        this.loggedInAdmin = admin;
    }

    public void start() {
        while (true) {
            ConsoleUI.printHeader("Admin Menu");
            System.out.println("1. Manage Products");
            System.out.println("2. Manage Users");
            System.out.println("3. View Reports");
            System.out.println("4. Increase Customer Credit");
            System.out.println("5. Logout");

            int choice = ConsoleUI.readInt("Enter choice: ");
            switch (choice) {
                case 1: manageProducts(); break;
                case 2: manageUsers(); break;
                case 3: viewReports(); break;
                case 4: increaseCustomerCredit(); break;
                case 5: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void manageProducts() {
        while (true) {
            ConsoleUI.printHeader("Manage Products");
            System.out.println("1. Add Product");
            System.out.println("2. Modify Product");
            System.out.println("3. Delete Product");
            System.out.println("4. View All Products");
            System.out.println("5. Search Product by Name");
            System.out.println("6. Back to Admin Menu");

            int choice = ConsoleUI.readInt("Enter choice: ");
            switch (choice) {
                case 1:
                    String name = ConsoleUI.readString("Enter product name: ");
                    double price = ConsoleUI.readDouble("Enter price: ");
                    int qty = ConsoleUI.readInt("Enter quantity: ");
                    Product p = inventoryService.addProduct(name, price, qty);
                    System.out.println("Product added with ID: " + p.getId());
                    break;
                case 2:
                    String idToMod = ConsoleUI.readString("Enter product ID to modify: ");
                    System.out.println("Enter new values (or 0/empty to skip):");
                    double newPrice = ConsoleUI.readDouble("New price (0 to skip): ");
                    int newQty = ConsoleUI.readInt("New quantity (-1 to skip): ");
                    Double np = newPrice > 0 ? newPrice : null;
                    Integer nq = newQty >= 0 ? newQty : null;
                    if (inventoryService.modifyProduct(idToMod, np, nq)) {
                        System.out.println("Product modified successfully.");
                    } else {
                        System.out.println("Product not found.");
                    }
                    break;
                case 3:
                    String idToDel = ConsoleUI.readString("Enter product ID to delete: ");
                    if (inventoryService.deleteProduct(idToDel)) {
                        System.out.println("Product deleted successfully.");
                    } else {
                        System.out.println("Product not found.");
                    }
                    break;
                case 4:
                    System.out.println("1. Sort by Product Name");
                    System.out.println("2. Sort by Product Price");
                    int sortChoice = ConsoleUI.readInt("Enter choice: ");
                    List<Product> products;
                    if (sortChoice == 1) products = inventoryService.getProductsSortedByName();
                    else products = inventoryService.getProductsSortedByPrice();
                    products.forEach(prod -> System.out.println(prod.getId() + " - " + prod.getName() + " - Rs." + prod.getPrice() + " - Qty: " + prod.getQuantity()));
                    break;
                case 5:
                    String query = ConsoleUI.readString("Enter name to search: ");
                    List<Product> results = inventoryService.searchProductByName(query);
                    if (results.isEmpty()) System.out.println("No products found.");
                    results.forEach(prod -> System.out.println(prod.getId() + " - " + prod.getName() + " - Rs." + prod.getPrice() + " - Qty: " + prod.getQuantity()));
                    break;
                case 6: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void manageUsers() {
        ConsoleUI.printHeader("Manage Users");
        System.out.println("1. Add Admin");
        System.out.println("2. Add Customer");
        int choice = ConsoleUI.readInt("Enter choice: ");
        String email = ConsoleUI.readString("Enter email: ");
        String pass = ConsoleUI.readString("Enter password: ");
        try {
            if (choice == 1) {
                userService.addAdmin(email, pass);
                System.out.println("Admin added.");
            } else if (choice == 2) {
                userService.addCustomer(email, pass);
                System.out.println("Customer added.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void viewReports() {
        ConsoleUI.printHeader("Reports");
        System.out.println("1. Low Stock Products");
        System.out.println("2. Products Never Purchased");
        System.out.println("3. Top Spending Customers");
        System.out.println("4. Admins With Highest Sales");
        int choice = ConsoleUI.readInt("Enter choice: ");
        
        switch (choice) {
            case 1:
                int threshold = ConsoleUI.readInt("Enter threshold quantity: ");
                reportService.getLowStockProducts(threshold).forEach(p -> 
                    System.out.println(p.getName() + " - Qty: " + p.getQuantity()));
                break;
            case 2:
                reportService.getProductsNeverPurchased().forEach(p -> 
                    System.out.println(p.getName() + " - Never purchased."));
                break;
            case 3:
                List<Map.Entry<User, Double>> topSpenders = reportService.getTopSpendingCustomers(5);
                topSpenders.forEach(e -> System.out.println(e.getKey().getEmail() + " - Rs." + e.getValue()));
                break;
            case 4:
                List<Map.Entry<User, Double>> topAdmins = reportService.getAdminsWithHighestSales(5);
                topAdmins.forEach(e -> System.out.println(e.getKey().getEmail() + " - Processed: Rs." + e.getValue()));
                break;
        }
    }

    private void increaseCustomerCredit() {
        String id = ConsoleUI.readString("Enter customer ID: ");
        double amt = ConsoleUI.readDouble("Enter amount to add: ");
        if (userService.increaseCustomerCredit(id, amt)) {
            System.out.println("Credit added successfully.");
        } else {
            System.out.println("Customer not found.");
        }
    }
}
