package com.example.CookingDaddy.Category;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Optional;

import org.postgresql.util.PGInterval;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.CookingDaddy.Recipe.Recipe;

@Repository
public class JdbcCategoryRepository implements CategoryRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    // tampilkan semua kategori
    public List<Category> findAll() {
        String sql = "SELECT ID, Name FROM Categories ORDER BY Name ASC";
        return jdbcTemplate.query(sql, this::mapRowToCategory);
    }

    // mengsave ke category saat (save resep baru)
    public int addCategoryToRecipe(int recipeId, int categoryId) {
        String sql = """
                INSERT INTO RecipeCategories (RecipeID,CategoryID)
                VALUES (?, ?)
                """;
        return jdbcTemplate.update(sql, recipeId, categoryId);
    }

    // filter resep by category (saat user klik kategori)
    public List<Recipe> findRecipesByCategoryId(int categoryId) {
        String sql = """
                SELECT r.*, u.Username as authorname
                FROM Recipes r
                JOIN RecipeCategories rc ON r.ID = rc.RecipeID
                JOIN Users u ON u.ID=r.UserID
                WHERE rc.CategoryID = ?
                """;
        return jdbcTemplate.query(sql, this::mapRowToRecipe, categoryId);
    }

    // menampilkan satu resep punya berapa kategori
    public List<Category> findCategoriesByRecipeId(int recipeId) {
        String sql = """
                SELECT c.ID, c.Name
                FROM Categories c
                JOIN RecipeCategories rc ON c.ID = rc.CategoryID
                WHERE rc.RecipeID = ?
                """;
        return jdbcTemplate.query(sql, this::mapRowToCategory, recipeId);
    }

    private Category mapRowToCategory(ResultSet resultSet, int rowNum) throws SQLException {
        return new Category(resultSet.getInt("id"), resultSet.getString("name"));
    }

    @Override
    public List<Category> show(String filter, String sort, int start, int show) {
        // TODO Auto-generated method stub
        String key = "%" + filter + "%";
        String sortBy = "";

        if (sort.equals("Desc name")) {
            sortBy = "name DESC";
        } else {
            sortBy = "name ASC";
        }

        String sql = "SELECT * FROM categories WHERE name ILIKE ? ORDER BY " + sortBy + " LIMIT ? OFFSET ?";

        try {
            List<Category> categories = jdbcTemplate.query(sql, this::mapRowToCategory, key, show, start);
            return categories;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public void addNewCategory(String name) {
        // TODO Auto-generated method stub
        String sql = "INSERT INTO categories (name) VALUES(?)";
        jdbcTemplate.update(sql, name);
    }

    @Override
    public void deleteCategory(String name) {
        // TODO Auto-generated method stub
        String sql = "DELETE FROM categories WHERE name = ?";
        jdbcTemplate.update(sql, name);
    }

    @Override
    public Optional<Category> findCategoriesByName(String name) {
        // TODO Auto-generated method stub
        String sql = "SELECT * FROM categories WHERE name = ?";

        try {
            List<Category> category = jdbcTemplate.query(sql, this::mapRowToCategory, name);
            return Optional.of(category.get(0));
        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public int deleteCategoriesFromRecipe(int recipeId) {
        return jdbcTemplate.update("DELETE FROM RecipeCategories WHERE RecipeID = ?", recipeId);
    }

    private Recipe mapRowToRecipe(ResultSet resultSet, int rowNum) throws SQLException {
        PGInterval interval = resultSet.getObject("duration", PGInterval.class);

        Duration duration = Duration.ofHours(interval.getHours())
                .plusMinutes(interval.getMinutes());

        Recipe recipe = new Recipe();
        recipe.setID(resultSet.getInt("ID"));
        recipe.setTitle(resultSet.getString("title"));
        recipe.setImagepath(resultSet.getString("imagepath"));
        recipe.setDescription(resultSet.getString("description"));
        recipe.setIngredients(resultSet.getString("ingredients"));
        recipe.setInstruction(resultSet.getString("instructions"));
        recipe.setDuration(duration);
        recipe.setUserID(resultSet.getInt("userid"));
        recipe.setUsername(resultSet.getString("authorname"));

        return recipe;
    }

    @Override
    public int countTotalCategory(String filter) {
        // TODO Auto-generated method stub
        String sql = "SELECT COUNT(*) FROM categories WHERE name ILIKE ?";
        String key = "%" + filter + "%";

        try {
            int totalCategory = jdbcTemplate.queryForObject(sql, Integer.class, key);
            return totalCategory;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    public List<Category> findCategoriesTOP(int userID) {
        String sql = """
                SELECT c.ID, c.Name
                FROM Categories c
                JOIN RecipeCategories rc ON c.ID = rc.CategoryID
                JOIN Recipes r ON r.ID = rc.RecipeID
                WHERE r.UserID = ?
                GROUP BY c.ID, c.Name
                ORDER BY COUNT(r.ID) DESC, c.Name ASC
                """;
        return jdbcTemplate.query(sql, this::mapRowToCategory, userID);
    }
}
