package com.supermarket.services;

import com.supermarket.models.Product;
import com.supermarket.repositories.ProductRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class InventoryService {
    private final ProductRepository productRepository;

    public InventoryService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product addProduct(String name, double price, int quantity) {
        Product product = new Product(name, price, quantity);
        productRepository.save(product);
        return product;
    }

    public boolean modifyProduct(String id, Double newPrice, Integer newQuantity) {
        Product product = productRepository.findById(id);
        if (product == null) return false;

        if (newPrice != null) product.setPrice(newPrice);
        if (newQuantity != null) product.setQuantity(newQuantity);
        
        return true;
    }

    public boolean deleteProduct(String id) {
        Product product = productRepository.findById(id);
        if (product != null) {
            productRepository.delete(id);
            return true;
        }
        return false;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> getProductsSortedByName() {
        return productRepository.findAll().stream()
                .sorted(Comparator.comparing(p -> p.getName().toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Product> getProductsSortedByPrice() {
        return productRepository.findAll().stream()
                .sorted(Comparator.comparingDouble(Product::getPrice))
                .collect(Collectors.toList());
    }

    public List<Product> searchProductByName(String name) {
        return productRepository.findAll().stream()
                .filter(p -> p.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }
    
    public Product getProductById(String id) {
        return productRepository.findById(id);
    }
}
