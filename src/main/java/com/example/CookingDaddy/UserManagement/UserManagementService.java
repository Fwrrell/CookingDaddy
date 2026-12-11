package com.example.CookingDaddy.UserManagement;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.CookingDaddy.Recipe.JdbcRecipeContentRepository;
import com.example.CookingDaddy.User.JdbcUserRepository;
import com.example.CookingDaddy.User.User;

@Service
public class UserManagementService {
    @Autowired
    JdbcUserRepository jdbcUserRepository;

    @Autowired
    JdbcRecipeContentRepository jdbcRecipeContentRepository;

    public boolean deleteUser(String email) {
        // Optional<User> userOpt = jdbcUserRepository.findByUsernameOrEmail(email);
        // User user = userOpt.get();

        int userid = jdbcUserRepository.getIdUserByEmail(email);
        // List<Integer> recipesid = jdbcRecipeContentRepository.getIdrecipeByUserid(userid);

        try {
            // if (recipesid != null) {
            //     for (Integer recipeid : recipesid) {
            //         jdbcRecipeContentRepository.deleteRecipeCategoryByIdReciepe(recipeid);
            //     }
            // }

            // jdbcRecipeContentRepository.deleteRecipeByIdUser(userid);
            jdbcUserRepository.deleteUser(email);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        
    }

    public boolean addUser(String username, String email, String fullname, String role) {
        Optional<User> user = jdbcUserRepository.findByUsernameOrEmail(email);

        if (user.isPresent()) {
            return false;
        }

        String password = "";

        // untuk generate random password
        for (int i = 0; i < 10; i++) {
            int rand = ((int) (Math.random() * 1000) + 1) % 10; // generate angka random dari 1 - 1000
            if (i % 2 == 0) {
                password += "" + rand;
            } else {
                char huruf = (char) ('A' + (rand % 26));
                password += huruf;
            }
        }

        try {
            jdbcUserRepository.addNewUser(username, email, fullname, password, role);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
