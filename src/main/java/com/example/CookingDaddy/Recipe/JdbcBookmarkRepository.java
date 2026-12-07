package com.example.CookingDaddy.Recipe;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository 
public class JdbcBookmarkRepository {
    @Autowired 
    JdbcTemplate jdbcTemplate;
    private Recipe mapRowToRecipe(ResultSet resultSet, int rowNum) throws SQLException {

        return new Recipe(
                resultSet.getInt("ID"),
                resultSet.getString("title"),
                resultSet.getString("imagepath"),
                resultSet.getString("Description"),
                resultSet.getString("Ingredients"),
                resultSet.getString("instruction"),
                resultSet.getString("duration"),
                resultSet.getInt("UserID"));
    }

    public int addbookmark(int userID,int recipeID){
        String sql="""
                INSERT INTO Bookmarks(?,?)
                """;
                return jdbcTemplate.update(sql, userID,recipeID);
    }
    public int deletebookmark(int userID,int recipeID){
        String sql="""
                DELETE FROM Bookmarks
                WHERE UserID=? AND RecipeID=?
                """;
                return jdbcTemplate.update(sql, userID,recipeID);
    }

    //cek status bookmark
    public boolean isbookmark(int userID,int recipeID){
        String sql="""
                SELECT COUNT(*)
                FROM Bookmarks
                WHERE UserID=? AND RecipeID=?
                """;
        Integer count=jdbcTemplate.queryForObject(sql, Integer.class,userID,recipeID);//mengembalikan 1 object
        if(count==null ||count<=0){
            return  false;
        }else{
            return  true;
        }
    
    }
      //tampilkan semua list bookmark dari user
        public List<Recipe> showallbookmark(int userID){
            String sql="""
                    SELECT r.ID, r.Title, r.ImagePath, r.Description, r.Ingredients, r.Instructions, r.Duration, r.UserID
                FROM Recipes r
                JOIN Bookmarks b ON r.ID = b.RecipeID
                WHERE b.UserID = ?
                    """;
                  List<Recipe> simpan=  jdbcTemplate.query(sql, this::mapRowToRecipe,userID);
                  return  simpan;
               
        }
}
