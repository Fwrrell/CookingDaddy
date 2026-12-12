package com.example.CookingDaddy.Recipe;

import java.util.Optional;

public interface RecipeContentRepo {
    Optional<Recipe> findbyId(int id);
    Integer save(Recipe recipe);
    int deletebyIDuserandIDrecipe(int recipeID, int userID);
}
