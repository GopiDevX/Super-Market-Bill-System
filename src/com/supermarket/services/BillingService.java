package com.supermarket.services;

import com.supermarket.models.*;
import com.supermarket.repositories.BillRepository;
import com.supermarket.repositories.TransactionRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class BillingService {
    private final BillRepository billRepository;
    private final TransactionRepository transactionRepository;
    private final InventoryService inventoryService;

    public BillingService(BillRepository billRepository, TransactionRepository transactionRepository, InventoryService inventoryService) {
        this.billRepository = billRepository;
        this.transactionRepository = transactionRepository;
        this.inventoryService = inventoryService;
    }

    public Bill processCheckout(Customer customer, Cart cart, String adminId) throws Exception {
        if (cart.getItems().isEmpty()) {
            throw new Exception("Cart is empty.");
        }

        // Verify stock once again before checkout
        for (CartItem item : cart.getItems()) {
            Product currentProduct = inventoryService.getProductById(item.getProduct().getId());
            if (currentProduct.getQuantity() < item.getQuantity()) {
                throw new Exception("Insufficient stock for product: " + currentProduct.getName());
            }
        }

        double totalAmount = cart.calculateTotal();
        double discount = 0.0;

        // Apply discount rule: 50 points -> Rs. 100 discount
        if (customer.getLoyaltyPoints() >= 50) {
            int bundlesOf50 = customer.getLoyaltyPoints() / 50;
            discount = bundlesOf50 * 100.0;
            if (discount > totalAmount) {
                discount = totalAmount; // Cannot discount more than total
                // Deduct proportional points roughly, or just all that were used
                // Requirements say: 50 points -> Rs. 100 discount on next bill. 
                // We'll consume points equivalent to discount applied.
                int pointsToDeduct = (int) (discount / 100) * 50;
                customer.deductLoyaltyPoints(pointsToDeduct);
            } else {
                customer.deductLoyaltyPoints(bundlesOf50 * 50);
            }
        }

        double finalAmount = totalAmount - discount;

        // Check credit balance
        if (customer.getCreditBalance() < finalAmount) {
            throw new Exception("Insufficient credit balance. You have Rs." + customer.getCreditBalance() + " but need Rs." + finalAmount);
        }

        // Proceed with transaction
        customer.deductCredit(finalAmount);

        // Deduct inventory
        for (CartItem item : cart.getItems()) {
            Product p = inventoryService.getProductById(item.getProduct().getId());
            p.deductQuantity(item.getQuantity());
        }

        // Rewards logic
        int pointsEarned = 0;
        if (finalAmount >= 5000) {
            customer.addCredit(100.0); // Cashback
        } else {
            pointsEarned = (int) (finalAmount / 100.0);
            customer.addLoyaltyPoints(pointsEarned);
        }

        // Create Bill Snapshot
        List<CartItem> snapshot = new ArrayList<>();
        for (CartItem i : cart.getItems()) {
            // we copy product so price changes don't affect old bills
            Product snapP = new Product(i.getProduct().getName(), i.getProduct().getPrice(), i.getProduct().getQuantity());
            snapshot.add(new CartItem(snapP, i.getQuantity()));
        }

        Bill bill = new Bill(customer.getId(), adminId, snapshot, totalAmount, discount, finalAmount, pointsEarned);
        billRepository.save(bill);

        Transaction transaction = new Transaction(bill.getId(), customer.getId(), finalAmount, PaymentStatus.SUCCESS);
        transactionRepository.save(transaction);

        return bill;
    }

    public List<Bill> getPurchaseHistory(String customerId) {
        return billRepository.findByCustomerId(customerId);
    }
    
    public List<Bill> getPurchaseHistorySortedByDate(String customerId) {
        return getPurchaseHistory(customerId).stream()
                .sorted(Comparator.comparing(Bill::getDate).reversed())
                .collect(Collectors.toList());
    }
}
