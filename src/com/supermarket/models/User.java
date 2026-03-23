package com.supermarket.models;

import java.util.UUID;

public abstract class User {
    private String id;
    private String email;
    private String password;
    private Role role;

    public User(String email, String password, Role role) {
        this.id = UUID.randomUUID().toString();
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public String getId() { return id; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }
}
