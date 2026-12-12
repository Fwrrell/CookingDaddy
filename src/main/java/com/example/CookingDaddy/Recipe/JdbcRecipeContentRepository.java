package com.example.CookingDaddy.Recipe;

import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcRecipeContentRepository implements  RecipeContentRepo {
    @Autowired
    private JdbcTemplate jdbcTemplate;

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

    // HALAMAN DETAIL RESEP
    public Optional<Recipe> findbyID(int id) {
        String sql = """
                   SELECT r.*, u.Username AS AuthorName
                FROM Recipes r
                JOIN Users u ON r.UserID = u.ID
                WHERE r.ID = ?
                    """;
        List<Recipe> simpan = jdbcTemplate.query(sql, this::mapRowToRecipe, id);
        return simpan.isEmpty() ? Optional.empty() : Optional.of(simpan.get(0));
    }

  public  Integer count(int userID){
        String sql="""
                SELECT COUNT(*)
                FROM Recipes 
                WHERE UserID=?
                """;
                return  jdbcTemplate.queryForObject(sql, Integer.class,userID);
    }

    // SAVE NEW RESEP
    Integer save(Recipe recipe) {
        String sql = """
                INSERT INTO Recipes ( Title, Imagepath,Description,Ingredients,InstructionS,Duration,UserID) VALUES(?,?,?,?,?,CAST(? AS INTERVAL),?)
                RETURNING ID
                """;
        return jdbcTemplate.queryForObject(sql, Integer.class,recipe.getTitle(), recipe.getImagepath(), recipe.getDescription(),
                recipe.getIngredients(), recipe.getInstruction(), recipe.getDuration(), recipe.getUserID());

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
                return     jdbcTemplate.update(sql,recipe.getTitle(), recipe.getImagepath(), recipe.getDescription(),
                recipe.getIngredients(), recipe.getInstruction(), recipe.getDuration(), recipe.getID(),recipe.getUserID() );
    }

    public List<Recipe> findall(){
        String sql="""
                SELECT r.*, u.Username AS authorname
                FROM Recipes r
                JOIN Users u ON u.ID=r.UserID
                ORDER BY r.ID DESC
                """;
                return  jdbcTemplate.query(sql, this::mapRowToRecipe);
    }

   

}
