package com.example.CookingDaddy.Recipe;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface RecipeContentRepo {
    Optional<Recipe> findbyId(int id);

    Recipe mapRowToRecipe(ResultSet resultSet, int rowNum) throws SQLException;

    Integer save(Recipe recipe);

    int deletebyIDuserandIDrecipe(int recipeID, int userID);

}
