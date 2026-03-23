package com.supermarket.services;

import com.supermarket.models.Cart;
import com.supermarket.models.Product;

import java.util.HashMap;
import java.util.Map;

public class CartService {
    private final Map<String, Cart> activeCarts;
    private final InventoryService inventoryService;

    public CartService(InventoryService inventoryService) {
        this.activeCarts = new HashMap<>();
        this.inventoryService = inventoryService;
    }

    public Cart getCart(String customerId) {
        return activeCarts.computeIfAbsent(customerId, k -> new Cart(customerId));
    }

    public boolean addToCart(String customerId, String productId, int quantity) {
        Product product = inventoryService.getProductById(productId);
        if (product == null) {
            System.out.println("Product not found.");
            return false;
        }
        if (product.getQuantity() < quantity) {
            System.out.println("Not enough stock available. Current stock: " + product.getQuantity());
            return false;
        }

        Cart cart = getCart(customerId);
        cart.addItem(product, quantity);
        return true;
    }

    public void removeFromCart(String customerId, String productId) {
        Cart cart = getCart(customerId);
        cart.removeItem(productId);
    }

    public void clearCart(String customerId) {
        activeCarts.remove(customerId);
    }
}
