package com.supermarket.models;

import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    private String id;
    private String billId;
    private String customerId;
    private double amount;
    private LocalDateTime timestamp;
    private PaymentStatus status;

    public Transaction(String billId, String customerId, double amount, PaymentStatus status) {
        this.id = UUID.randomUUID().toString();
        this.billId = billId;
        this.customerId = customerId;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
        this.status = status;
    }

    public String getId() { return id; }
    public String getBillId() { return billId; }
    public String getCustomerId() { return customerId; }
    public double getAmount() { return amount; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public PaymentStatus getStatus() { return status; }
}
