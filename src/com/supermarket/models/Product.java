package com.supermarket.models;

import java.util.UUID;

public class Product {
    private static int counter = 1;
    private String id;
    private String name;
    private double price;
    private int quantity;

    public Product(String name, double price, int quantity) {
        this.id = "P" + (counter++);
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public void addQuantity(int amount) { this.quantity += amount; }
    public void deductQuantity(int amount) { this.quantity -= amount; }
}
