package com.supermarket.repositories;

import com.supermarket.models.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TransactionRepository {
    private final DataStore dataStore = DataStore.getInstance();

    public void save(Transaction transaction) {
        dataStore.getTransactions().add(transaction);
    }

    public List<Transaction> findAll() {
        return new ArrayList<>(dataStore.getTransactions());
    }

    public List<Transaction> findByCustomerId(String customerId) {
        return dataStore.getTransactions().stream()
                .filter(t -> t.getCustomerId().equals(customerId))
                .collect(Collectors.toList());
    }
}
