package com.supermarket.services;

import com.supermarket.models.Bill;
import com.supermarket.models.CartItem;
import com.supermarket.models.Product;
import com.supermarket.models.User;
import com.supermarket.repositories.BillRepository;
import com.supermarket.repositories.UserRepository;

import java.util.*;
import java.util.stream.Collectors;

public class ReportService {
    private final InventoryService inventoryService;
    private final BillRepository billRepository;
    private final UserRepository userRepository;

    public ReportService(InventoryService inventoryService, BillRepository billRepository, UserRepository userRepository) {
        this.inventoryService = inventoryService;
        this.billRepository = billRepository;
        this.userRepository = userRepository;
    }

    public List<Product> getLowStockProducts(int threshold) {
        return inventoryService.getAllProducts().stream()
                .filter(p -> p.getQuantity() <= threshold)
                .collect(Collectors.toList());
    }

    public List<Product> getProductsNeverPurchased() {
        Set<String> purchasedProductNames = new HashSet<>();
        for (Bill bill : billRepository.findAll()) {
            for (CartItem item : bill.getCartSnapshot()) {
                purchasedProductNames.add(item.getProduct().getName());
            }
        }

        return inventoryService.getAllProducts().stream()
                .filter(p -> !purchasedProductNames.contains(p.getName()))
                .collect(Collectors.toList());
    }

    public List<Map.Entry<User, Double>> getTopSpendingCustomers(int limit) {
        Map<String, Double> customerSpending = new HashMap<>();
        for (Bill bill : billRepository.findAll()) {
            customerSpending.put(bill.getCustomerId(), 
                customerSpending.getOrDefault(bill.getCustomerId(), 0.0) + bill.getFinalAmount());
        }

        return customerSpending.entrySet().stream()
                .map(entry -> new AbstractMap.SimpleEntry<>(userRepository.findById(entry.getKey()), entry.getValue()))
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<Map.Entry<User, Double>> getAdminsWithHighestSales(int limit) {
        Map<String, Double> adminSales = new HashMap<>();
        for (Bill bill : billRepository.findAll()) {
            if (bill.getProcessedByAdminId() != null) {
                adminSales.put(bill.getProcessedByAdminId(), 
                    adminSales.getOrDefault(bill.getProcessedByAdminId(), 0.0) + bill.getFinalAmount());
            }
        }

        return adminSales.entrySet().stream()
                .map(entry -> new AbstractMap.SimpleEntry<>(userRepository.findById(entry.getKey()), entry.getValue()))
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .limit(limit)
                .collect(Collectors.toList());
    }
}
