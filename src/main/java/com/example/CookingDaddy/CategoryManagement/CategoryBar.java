package com.example.CookingDaddy.CategoryManagement;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CategoryBar {
    private String namaCategory;

    private int totalRecipe;

    private int height;
}
