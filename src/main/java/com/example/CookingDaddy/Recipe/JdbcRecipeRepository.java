package com.example.CookingDaddy.Recipe;

import java.sql.Array;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.postgresql.util.PGInterval;
import org.postgresql.util.PGobject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.CookingDaddy.Category.Category;

@Repository
public class JdbcRecipeRepository implements RecipeRepository {
	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Override
	public List<Recipe> findAll() {
		String sql = "" +
				"SELECT " +
				"    r.*, " +
				"    u.username, " +
				"    cat.categories, " +
				"    v.upvotes, " +
				"    v.downvotes " +
				"FROM Recipes r " +
				"JOIN Users u ON r.UserID = u.ID " +
				"LEFT JOIN ( " +
				"    SELECT " +
				"        rc.recipeid, " +
				"        ARRAY_AGG((c.id, c.name)) AS categories " +
				"    FROM RecipeCategories rc " +
				"    JOIN Categories c ON rc.categoryid = c.id " +
				"    GROUP BY rc.recipeid " +
				") cat ON r.ID = cat.recipeid " +
				"LEFT JOIN ( " +
				"    SELECT " +
				"        recipeid, " +
				"        COUNT(*) FILTER (WHERE vote = 'upvote') AS upvotes, " +
				"        COUNT(*) FILTER (WHERE vote = 'downvote') AS downvotes " +
				"    FROM Votes " +
				"    GROUP BY recipeid " +
				") v ON r.ID = v.recipeid; ";

		return jdbcTemplate.query(sql, this::mapRowToRecipe);
	}

	private Recipe mapRowToRecipe(ResultSet rs, int rowNum) throws SQLException {
		PGInterval interval = rs.getObject("duration", PGInterval.class);

		Duration duration = Duration.ofHours(interval.getHours())
				.plusMinutes(interval.getMinutes());

		Array categoriesArray = rs.getArray("categories");
		List<Category> categoriesList = new ArrayList<>();

		if (categoriesArray != null) {
			Object[] categories = (Object[]) categoriesArray.getArray();

			for (Object category : categories) {
				PGobject pgCategory = (PGobject) category;
				String[] parts = pgCategory.getValue()
						.substring(1, pgCategory.getValue().length() - 1).trim()
						.split(",", 2);

				if (parts[1].charAt(0) == '"' && parts[1].charAt(parts[1].length() - 1) == '"') {
					parts[1] = parts[1].substring(1, parts[1].length() - 1);
				}
				categoriesList.add(new Category(Integer.parseInt(parts[0]), parts[1]));
			}
		}

		return new Recipe(
				rs.getInt("id"),
				rs.getString("title"),
				rs.getString("imagePath"),
				rs.getString("description"),
				rs.getString("ingredients"),
				rs.getString("instructions"),
				duration,
				rs.getInt("id"),
				rs.getString("username"),
				categoriesList,
				rs.getInt("upvotes"),
				rs.getInt("downvotes"));
	}

}
