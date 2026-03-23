package com.supermarket.models;

public class Admin extends User {
    public Admin(String email, String password) {
        super(email, password, Role.ADMIN);
    }
}
