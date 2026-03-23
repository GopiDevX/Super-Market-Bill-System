package com.supermarket.controllers;

import com.supermarket.models.User;
import com.supermarket.services.AuthService;
import com.supermarket.utils.ConsoleUI;

public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public User login() {
        ConsoleUI.printHeader("Login");
        String email = ConsoleUI.readString("Enter email: ");
        String password = ConsoleUI.readString("Enter password: ");

        User user = authService.login(email, password);
        if (user != null) {
            System.out.println("Login successful! Welcome, " + user.getRole());
            return user;
        } else {
            System.out.println("Invalid email or password.");
            return null;
        }
    }
}
