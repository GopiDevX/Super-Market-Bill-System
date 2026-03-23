package com.supermarket.models;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class Bill {
    private String id;
    private String customerId;
    private String processedByAdminId;
    private LocalDate date;
    private List<CartItem> cartSnapshot; // Copy of items at the time of purchase
    private double totalAmount;
    private double discountApplied;
    private double finalAmount;
    private int loyaltyPointsEarned;

    public Bill(String customerId, String processedByAdminId, List<CartItem> cartSnapshot, 
                double totalAmount, double discountApplied, double finalAmount, int loyaltyPointsEarned) {
        this.id = UUID.randomUUID().toString();
        this.customerId = customerId;
        this.processedByAdminId = processedByAdminId;
        this.date = LocalDate.now();
        this.cartSnapshot = cartSnapshot;
        this.totalAmount = totalAmount;
        this.discountApplied = discountApplied;
        this.finalAmount = finalAmount;
        this.loyaltyPointsEarned = loyaltyPointsEarned;
    }

    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public String getProcessedByAdminId() { return processedByAdminId; }
    public LocalDate getDate() { return date; }
    public List<CartItem> getCartSnapshot() { return cartSnapshot; }
    public double getTotalAmount() { return totalAmount; }
    public double getDiscountApplied() { return discountApplied; }
    public double getFinalAmount() { return finalAmount; }
    public int getLoyaltyPointsEarned() { return loyaltyPointsEarned; }
}
