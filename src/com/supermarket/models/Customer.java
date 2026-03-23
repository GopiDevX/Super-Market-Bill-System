package com.supermarket.models;

public class Customer extends User {
    private double creditBalance;
    private int loyaltyPoints;

    public Customer(String email, String password) {
        super(email, password, Role.CUSTOMER);
        this.creditBalance = 1000.0;
        this.loyaltyPoints = 0;
    }

    public double getCreditBalance() { return creditBalance; }
    public void setCreditBalance(double creditBalance) { this.creditBalance = creditBalance; }
    public int getLoyaltyPoints() { return loyaltyPoints; }
    public void setLoyaltyPoints(int loyaltyPoints) { this.loyaltyPoints = loyaltyPoints; }
    public void addCredit(double amount) { this.creditBalance += amount; }
    public void deductCredit(double amount) { this.creditBalance -= amount; }
    public void addLoyaltyPoints(int points) { this.loyaltyPoints += points; }
    public void deductLoyaltyPoints(int points) { this.loyaltyPoints -= points; }
}
