package com.example.CookingDaddy.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
<<<<<<< HEAD
    void store(User user) throws Exception;

=======
    User createUser(User user) throws Exception;
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
>>>>>>> main
    Optional<User> findByUsernameOrEmail(String identifier);

    List<User> getAllUsers();

    void addNewUser(String username, String email, String fullname, String password, String role);

    void deleteUser(String email);

    int getIdUserByEmail(String email);

    List<User> getUserByFilter(String filter);

    int countTotalUsers(String filter);

    List<User> show(String filter, String sort, int start, int show);

} 
