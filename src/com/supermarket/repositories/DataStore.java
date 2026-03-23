package com.supermarket.repositories;

import com.supermarket.models.Bill;
import com.supermarket.models.Product;
import com.supermarket.models.Transaction;
import com.supermarket.models.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataStore {
    private static DataStore instance;

    private final Map<String, User> userById;
    private final Map<String, User> userByEmail;
    private final Map<String, Product> productById;
    private final List<Bill> bills;
    private final List<Transaction> transactions;

    private DataStore() {
        userById = new HashMap<>();
        userByEmail = new HashMap<>();
        productById = new HashMap<>();
        bills = new ArrayList<>();
        transactions = new ArrayList<>();
    }

    public static DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    public Map<String, User> getUserById() { return userById; }
    public Map<String, User> getUserByEmail() { return userByEmail; }
    public Map<String, Product> getProductById() { return productById; }
    public List<Bill> getBills() { return bills; }
    public List<Transaction> getTransactions() { return transactions; }
}
