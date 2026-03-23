package com.supermarket.repositories;

import com.supermarket.models.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductRepository {
    private final DataStore dataStore = DataStore.getInstance();

    public void save(Product product) {
        dataStore.getProductById().put(product.getId(), product);
    }

    public Product findById(String id) {
        return dataStore.getProductById().get(id);
    }

    public void delete(String id) {
        dataStore.getProductById().remove(id);
    }

    public List<Product> findAll() {
        return new ArrayList<>(dataStore.getProductById().values());
    }

    public Optional<Product> findByName(String name) {
        return dataStore.getProductById().values().stream()
                .filter(p -> p.getName().equalsIgnoreCase(name))
                .findFirst();
    }
}
