package com.example.CookingDaddy.CategoryManagement;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CategoryTotalRecipe {
    private int id;

    private String name;

    private int totalRecipe;
}
