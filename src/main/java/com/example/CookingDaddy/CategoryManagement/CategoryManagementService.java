package com.example.CookingDaddy.CategoryManagement;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.CookingDaddy.Category.Category;
import com.example.CookingDaddy.Category.JdbcCategoryRepository;

@Service
public class CategoryManagementService {
    @Autowired
    JdbcCategoryRepository jdbcCategoryRepository;

    public boolean addCategory(String name) {
        Optional<Category> category = jdbcCategoryRepository.findCategoriesByName(name);

        if (category.isPresent()) {
            return false;
        }

        try {
            jdbcCategoryRepository.addNewCategory(name);
            return true;
        } catch (Exception e) {
            // TODO: handle exception
            return false;
        }
    }

    public boolean deleteCategory(String name) {
        try{
            jdbcCategoryRepository.deleteCategory(name);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
