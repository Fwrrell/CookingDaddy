package com.example.CookingDaddy.Category;

import java.util.List;
import java.util.Optional;

import com.example.CookingDaddy.Recipe.Recipe;

public interface CategoryRepository {
    List<Category> findAll();

    int addCategoryToRecipe(int recipeId, int categoryId);

    List<Recipe> findRecipesByCategoryId(int categoryId);

    List<Category> findCategoriesByRecipeId(int recipeId);

    Optional<Category> findCategoriesByName(String name);

    int countTotalCategory(String filter);

    List<Category> show(String filter, String sort, int start, int show);

    void addNewCategory(String name);

    void deleteCategory(String name);

    int deleteCategoriesFromRecipe(int recipeId);
}
