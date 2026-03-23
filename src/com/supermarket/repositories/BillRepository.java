package com.supermarket.repositories;

import com.supermarket.models.Bill;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BillRepository {
    private final DataStore dataStore = DataStore.getInstance();

    public void save(Bill bill) {
        dataStore.getBills().add(bill);
    }

    public List<Bill> findAll() {
        return new ArrayList<>(dataStore.getBills());
    }

    public List<Bill> findByCustomerId(String customerId) {
        return dataStore.getBills().stream()
                .filter(b -> b.getCustomerId().equals(customerId))
                .collect(Collectors.toList());
    }

    public Bill findById(String id) {
        return dataStore.getBills().stream()
                .filter(b -> b.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}
