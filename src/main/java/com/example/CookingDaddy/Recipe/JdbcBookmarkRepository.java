package com.example.CookingDaddy.Recipe;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.util.List;

import org.postgresql.util.PGInterval;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcBookmarkRepository {
	@Autowired
	JdbcTemplate jdbcTemplate;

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

	public int addbookmark(int userID, int recipeID) {
		if (isbookmark(userID, recipeID)) {
			return 0;
		}
		String sql = """
				INSERT INTO Bookmarks (UserID, RecipeID)
				VALUES (?, ?)
				""";
		return jdbcTemplate.update(sql, userID, recipeID);
	}

	public int deletebookmark(int userID, int recipeID) {
		String sql = """
				DELETE FROM Bookmarks
				WHERE UserID=? AND RecipeID=?
				""";
		return jdbcTemplate.update(sql, userID, recipeID);
	}

	// cek status bookmark
	public boolean isbookmark(int userID, int recipeID) {
		String sql = """
				SELECT COUNT(*)
				FROM Bookmarks
				WHERE UserID=? AND RecipeID=?
				""";
		Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userID, recipeID);// mengembalikan 1 object
		if (count == null || count <= 0) {
			return false;
		} else {
			return true;
		}

	}

	// tampilkan semua list bookmark dari user
	public List<Recipe> showallbookmark(int userID) {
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
				JOIN Bookmarks b ON r.ID = b.RecipeID
				JOIN Users u ON u.ID = r.UserID
				WHERE b.UserID = ?
				ORDER BY r.ID DESC
				""";
		return  jdbcTemplate.query(sql, (rs,rowNum)->{
    Recipe  recipe=mapRowToRecipe(rs,rowNum);
    recipe.setUpvotes(rs.getInt("upvotes"));
    recipe.setDownvotes(rs.getInt("downvotes"));
    return recipe;
 },userID  );
	}
}
