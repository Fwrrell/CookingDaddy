package com.example.CookingDaddy.User;

import java.util.Optional;

public interface UserRepository {
    User createUser(User user) throws Exception;
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    Optional<User> findByUsernameOrEmail(String identifier);
} 
