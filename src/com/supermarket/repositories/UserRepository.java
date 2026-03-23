package com.supermarket.repositories;

import com.supermarket.models.User;

import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    private final DataStore dataStore = DataStore.getInstance();

    public void save(User user) {
        dataStore.getUserById().put(user.getId(), user);
        dataStore.getUserByEmail().put(user.getEmail(), user);
    }

    public User findByEmail(String email) {
        return dataStore.getUserByEmail().get(email);
    }

    public User findById(String id) {
        return dataStore.getUserById().get(id);
    }

    public List<User> findAll() {
        return new ArrayList<>(dataStore.getUserById().values());
    }
}
