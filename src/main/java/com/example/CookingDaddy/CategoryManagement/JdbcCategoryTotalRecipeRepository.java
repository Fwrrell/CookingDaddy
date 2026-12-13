package com.example.CookingDaddy.CategoryManagement;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcCategoryTotalRecipeRepository implements CategoryTotalRecipeRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public List<CategoryTotalRecipe> countCategoryTotalRecipe() {
        // TODO Auto-generated method stub
        String sql = """
                SELECT categories.id, categories.name, COUNT(recipecategories.recipeid) AS total_recipe
                FROM categories
                JOIN recipecategories ON recipecategories.categoryid = categories.id
                GROUP BY categories.id, categories.name
                 """;

        try {
            List<CategoryTotalRecipe> categories = jdbcTemplate.query(sql, this::mapRowCategoryTotalRecipe);
            return categories;
        } catch (Exception e) {
            // TODO: handle exception
            return null;
        }
    }

    @Override
    public int countAllRecipesWithCategory() {
        // TODO Auto-generated method stub
        String sql = "SELECT COUNT(*) FROM recipecategories";

        try {
            int totalRecipesWithCategory = jdbcTemplate.queryForObject(sql, Integer.class);
            return totalRecipesWithCategory;
        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            return -1;
        }
    }

    private CategoryTotalRecipe mapRowCategoryTotalRecipe(ResultSet resultSet, int rowNum) throws SQLException {
        return new CategoryTotalRecipe(resultSet.getInt("id"), resultSet.getString("name"),
                resultSet.getInt("total_recipe"));
    }
}
