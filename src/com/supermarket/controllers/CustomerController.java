package com.supermarket.controllers;

import com.supermarket.models.Bill;
import com.supermarket.models.Cart;
import com.supermarket.models.CartItem;
import com.supermarket.models.Customer;
import com.supermarket.models.Product;
import com.supermarket.services.BillingService;
import com.supermarket.services.CartService;
import com.supermarket.services.InventoryService;
import com.supermarket.utils.ConsoleUI;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class CustomerController {
    private final InventoryService inventoryService;
    private final CartService cartService;
    private final BillingService billingService;
    private final Customer loggedInCustomer;

    public CustomerController(InventoryService inventoryService, CartService cartService, BillingService billingService, Customer customer) {
        this.inventoryService = inventoryService;
        this.cartService = cartService;
        this.billingService = billingService;
        this.loggedInCustomer = customer;
    }

    public void start() {
        while (true) {
            ConsoleUI.printHeader("Customer Menu - Balance: Rs." + loggedInCustomer.getCreditBalance() + " | Points: " + loggedInCustomer.getLoyaltyPoints());
            System.out.println("1. View All Products");
            System.out.println("2. Add Product to Cart");
            System.out.println("3. View Cart");
            System.out.println("4. Modify/Remove Items from Cart");
            System.out.println("5. Proceed to Checkout");
            System.out.println("6. View Purchase History");
            System.out.println("7. Logout");

            int choice = ConsoleUI.readInt("Enter choice: ");
            switch (choice) {
                case 1: viewAllProducts(); break;
                case 2: addProductToCart(); break;
                case 3: viewCart(); break;
                case 4: modifyCart(); break;
                case 5: proceedToCheckout(); break;
                case 6: viewPurchaseHistory(); break;
                case 7: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void viewAllProducts() {
        ConsoleUI.printHeader("Products");
        List<Product> products = inventoryService.getAllProducts();
        if (products.isEmpty()) {
            System.out.println("No products available.");
            return;
        }
        for (Product product : products) {
            System.out.println(product.getId() + " - " + product.getName() + " - Rs." + product.getPrice() + " - Stock: " + product.getQuantity());
        }
    }

    private void addProductToCart() {
        viewAllProducts();
        String productId = ConsoleUI.readString("Enter product ID to add: ");
        int quantity = ConsoleUI.readInt("Enter quantity: ");
        if (cartService.addToCart(loggedInCustomer.getId(), productId, quantity)) {
            System.out.println("Product added to cart.");
        }
    }

    private void viewCart() {
        Cart cart = cartService.getCart(loggedInCustomer.getId());
        ConsoleUI.printHeader("Your Cart");
        if (cart.getItems().isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }
        for (CartItem item : cart.getItems()) {
            System.out.println(item.getProduct().getId() + " - " + item.getProduct().getName() + " x" + item.getQuantity() + " = Rs." + item.getTotalPrice());
        }
        System.out.println("Total: Rs." + cart.calculateTotal());
    }

    private void modifyCart() {
        viewCart();
        Cart cart = cartService.getCart(loggedInCustomer.getId());
        if (cart.getItems().isEmpty()) return;

        System.out.println("1. Update Quantity");
        System.out.println("2. Remove Product");
        int choice = ConsoleUI.readInt("Enter choice: ");
        String productId = ConsoleUI.readString("Enter Product ID: ");

        if (choice == 1) {
            int newQuantity = ConsoleUI.readInt("Enter new quantity: ");
            Product p = inventoryService.getProductById(productId);
            if (p != null && p.getQuantity() >= newQuantity) {
                cart.updateQuantity(productId, newQuantity);
                System.out.println("Quantity updated.");
            } else {
                System.out.println("Insufficient stock or invalid product.");
            }
        } else if (choice == 2) {
            cartService.removeFromCart(loggedInCustomer.getId(), productId);
            System.out.println("Product removed from cart.");
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private void proceedToCheckout() {
        Cart cart = cartService.getCart(loggedInCustomer.getId());
        if (cart.getItems().isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }

        try {
            Bill bill = billingService.processCheckout(loggedInCustomer, cart, null);
            cartService.clearCart(loggedInCustomer.getId());
            
            ConsoleUI.printHeader("Checkout Successful");
            System.out.println("Bill ID: " + bill.getId());
            System.out.println("Total: Rs." + bill.getTotalAmount());
            System.out.println("Discount Applied: Rs." + bill.getDiscountApplied());
            System.out.println("Final amount paid: Rs." + bill.getFinalAmount());
            System.out.println("Remaining Credit Balance: Rs." + loggedInCustomer.getCreditBalance());
            System.out.println("Loyalty points earned: " + bill.getLoyaltyPointsEarned() + " | Total: " + loggedInCustomer.getLoyaltyPoints());
            
        } catch (Exception e) {
            System.out.println("Checkout Failed: " + e.getMessage());
        }
    }

    private void viewPurchaseHistory() {
        List<Bill> history = billingService.getPurchaseHistorySortedByDate(loggedInCustomer.getId());
        ConsoleUI.printHeader("Purchase History");
        if (history.isEmpty()) {
            System.out.println("No past purchases found.");
            return;
        }

        for (Bill bill : history) {
            System.out.println("Bill ID: " + bill.getId() + " | Date: " + bill.getDate().format(DateTimeFormatter.ISO_LOCAL_DATE) + " | Paid: Rs." + bill.getFinalAmount());
            for (CartItem item : bill.getCartSnapshot()) {
                System.out.println("  - " + item.getProduct().getName() + " x" + item.getQuantity());
            }
        }
    }
}
