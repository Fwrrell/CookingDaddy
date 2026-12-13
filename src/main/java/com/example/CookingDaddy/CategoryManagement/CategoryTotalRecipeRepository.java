package com.example.CookingDaddy.CategoryManagement;

import java.util.List;

public interface CategoryTotalRecipeRepository {
    List<CategoryTotalRecipe> countCategoryTotalRecipe();

    int countAllRecipesWithCategory();
}
