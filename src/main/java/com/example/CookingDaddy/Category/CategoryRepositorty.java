package com.example.CookingDaddy.Category;

import java.util.List;

import com.example.CookingDaddy.Recipe.Recipe;

public interface CategoryRepositorty {
    List<Category> findALLcatgeories();

    int addCategoryToRecipe(int recipeId, int categoryId);

    List<Recipe> findRecipesByCategoryId(int categoryId);

    List<Category> findCategoriesByRecipeId(int recipeId);

    
}
