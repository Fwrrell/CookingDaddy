package com.example.CookingDaddy.User;

public class DuplicateUsernameException extends RuntimeException {
    public DuplicateUsernameException(String username) {
        super(String.format("Username '%s' already exists", username));
    }
}
