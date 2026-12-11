package com.example.CookingDaddy.Category;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.CookingDaddy.Recipe.Recipe;

@Repository 
public class JdbcCategoryRepository {
    @Autowired 
    private  JdbcTemplate jdbcTemplate;
    Category maprowtocategory(ResultSet resultSet, int rowNum) throws SQLException{
       return  new Category(
        resultSet.getInt("id"),
        resultSet.getString("name")
       );
    }

       private Recipe mapRowToRecipe(ResultSet resultSet, int rowNum) throws SQLException {

        return new Recipe(
                resultSet.getInt("ID"),
                resultSet.getString("title"),
                resultSet.getString("imagepath"),
                resultSet.getString("Description"),
                resultSet.getString("Ingredients"),
                resultSet.getString("Instructions"),
                resultSet.getString("duration"),
                resultSet.getInt("UserID"),
                resultSet.getString("authorname")
            );
    }


    //tampilkan semua kategori
    public List<Category> findALLcatgeories(){
        String sql = "SELECT ID, Name FROM Categories ORDER BY Name ASC";
        return  jdbcTemplate.query(sql, this::maprowtocategory);
    }
    //mengsave ke category saat (save resep baru)
    public int addCategoryToRecipe(int recipeId, int categoryId) {
    String sql = """
            INSERT INTO RecipeCategories (RecipeID,CategoryID)
            VALUES (?, ?)
            """;
    return jdbcTemplate.update(sql, recipeId, categoryId);
}

    //filter resep by category (saat user klik kategori)
    public List<Recipe> findRecipesByCategoryId(int categoryId) {
    String sql = """
            SELECT r*, u.Username as authorname
            FROM Recipes r
            JOIN RecipeCategories rc ON r.ID = rc.RecipeID
            JOIN Users u ON u.ID=r.UserID
            WHERE rc.CategoryID = ?
            """;
    return jdbcTemplate.query(sql, this::mapRowToRecipe, categoryId);
    }

    //menampilkan satu resep punya berapa kategori
    public List<Category> findCategoriesByRecipeId(int recipeId) {
    String sql = """
            SELECT c.ID, c.Name
            FROM Categories c
            JOIN RecipeCategories rc ON c.ID = rc.CategoryID
            WHERE rc.RecipeID = ?
            """;
          return   jdbcTemplate.query(sql, this::maprowtocategory,recipeId);
    }

    public List<Category> findCategoriesTOP(int userID){
          String sql = """
        SELECT c.ID, c.Name
        FROM Categories c
        JOIN RecipeCategories rc ON c.ID = rc.CategoryID
        JOIN Recipes r ON r.ID = rc.RecipeID
        WHERE r.UserID = ?
        GROUP BY c.ID, c.Name
        ORDER BY COUNT(r.ID) DESC, c.Name ASC
        """;
         return jdbcTemplate.query(sql, this::maprowtocategory, userID);
    }
}
