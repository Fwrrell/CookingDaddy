package com.example.CookingDaddy.Recipe;

import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcRecipeContentRepository implements RecipeContentRepo {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public Recipe mapRowToRecipe(ResultSet resultSet, int rowNum) throws SQLException {
        return new Recipe(
                resultSet.getInt("ID"),
                resultSet.getString("title"),
                resultSet.getString("imagepath"),
                resultSet.getString("Description"),
                resultSet.getString("Ingredients"),
                resultSet.getString("instruction"),
                resultSet.getString("duration"));
    }

    // HALAMAN DETAIL RESEP
    @Override
    public Optional<Recipe> findbyId(int id) {
         String sql = """
                   SELECT r.*, u.Username AS AuthorName
                FROM Recipes r
                JOIN Users u ON r.UserID = u.ID
                WHERE r.ID = ?
                    """;
        List<Recipe> simpan = jdbcTemplate.query(sql, this::mapRowToRecipe, id);
        return simpan.isEmpty() ? Optional.empty() : Optional.of(simpan.get(0));
    }

    // SAVE NEW RESEP
    public Integer save(Recipe recipe) {
        String sql = """
                INSERT INTO Recipe ( title, imagepath,Description,Ingredients,instruction,duration) VALUES(?,?,?,?,?,?::INTERVAL)
                RETURNING ID
                """;
        return jdbcTemplate.update(sql, recipe.getTitle(), recipe.getImagepath(), recipe.getDescription(),
                recipe.getIngredients(), recipe.getInstruction(), recipe.getDuration());

    }

    // DELETE RESEP
    @Override
    public int deletebyIDuserandIDrecipe(int recipeID, int userID) {
        String sql = """
                DELETE From Recipes
                WHERE ID=? AND
                """; // user ID nya belom
        return jdbcTemplate.update(sql, recipeID, userID);
    }
}
