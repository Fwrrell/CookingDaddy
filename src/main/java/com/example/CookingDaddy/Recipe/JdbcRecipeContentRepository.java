package com.example.CookingDaddy.Recipe;

import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.List;
import java.util.Optional;

import org.postgresql.util.PGInterval;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.time.Duration;

@Repository
public class JdbcRecipeContentRepository implements RecipeContentRepo {
    @Autowired
    private JdbcTemplate jdbcTemplate;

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

    public Integer count(int userID) {
        String sql = """
                SELECT COUNT(*)
                FROM Recipes
                WHERE UserID=?
                """;
        return jdbcTemplate.queryForObject(sql, Integer.class, userID);
    }

    // SAVE NEW RESEP
    public Integer save(Recipe recipe) {
        String sql = """
                INSERT INTO Recipes ( Title, Imagepath,Description,Ingredients,InstructionS,Duration,UserID) VALUES(?,?,?,?,?,CAST(? AS INTERVAL),?)
                RETURNING ID
                """;
        return jdbcTemplate.queryForObject(sql, Integer.class, recipe.getTitle(), recipe.getImagepath(),
                recipe.getDescription(),
                recipe.getIngredients(), recipe.getInstruction(), recipe.getDuration().toString(), recipe.getUserID());

    }

    // DELETE RESEP
    public int deletebyIDuserandIDrecipe(int recipeID, int userID) {
        String sql = """
                DELETE From Recipes
                WHERE ID=? AND  UserID=?
                """; // user ID nya belom
        return jdbcTemplate.update(sql, recipeID, userID);

    }

    public int updaterecipe(Recipe recipe) {
        String sql = """
                    UPDATE Recipes
                    SET Title=?,
                    ImagePath = ?,
                    Description = ?,
                    Ingredients = ?,
                    instructions = ?,
                    duration = ?::INTERVAL
                WHERE ID = ? AND UserID = ?
                    """;
        return jdbcTemplate.update(sql, recipe.getTitle(), recipe.getImagepath(), recipe.getDescription(),
                recipe.getIngredients(), recipe.getInstruction(), recipe.getDuration().toString(), recipe.getID(),
                recipe.getUserID());
    }

    public List<Recipe> findall() {
        String sql = """
                SELECT r.*, u.Username AS authorname
                FROM Recipes r
                JOIN Users u ON u.ID=r.UserID
                ORDER BY r.ID DESC
                """;
        return jdbcTemplate.query(sql, this::mapRowToRecipe);
    }

    public List<Recipe> findByUserId(int userId) {
        String sql = """
                SELECT r.*, u.Username AS authorname,
                    (
                        SELECT COUNT(*)
                        FROM Votes v
                        WHERE v.RecipeID = r.ID AND v.Vote = 'upvote'
                    ) AS upvotes,
                    (
                        SELECT COUNT(*)
                        FROM Votes v
                        WHERE v.RecipeID = r.ID AND v.Vote = 'downvote'
                    ) AS downvotes
                FROM Recipes r
                JOIN Users u ON u.ID = r.UserID
                WHERE r.UserID = ?
                ORDER BY r.ID DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Recipe recipe = mapRowToRecipe(rs, rowNum);
            recipe.setUpvotes(rs.getInt("upvotes"));
            recipe.setDownvotes(rs.getInt("downvotes"));
            return recipe;
        }, userId);
    }
}
