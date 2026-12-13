package com.example.CookingDaddy.Recipe;

import java.sql.Array;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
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
	public List<Recipe> findAll(RecipeFilter recipeFilter) {
		String bookmarkJoinStr = "";
		if (recipeFilter.getBookmarkedBy() != null) {
			bookmarkJoinStr = "JOIN Bookmarks b ON r.ID = b.RecipeID ";
		}

		String sql = "" +
				"SELECT " +
				"    r.*, " +
				"    u.username, " +
				"    cat.categories, " +
				"    COALESCE(v.upvotes, 0) as upvotes, " +
				"    COALESCE(v.downvotes, 0) as downvotes " +
				"FROM Recipes r " +
				"JOIN Users u ON r.UserID = u.ID " +
				bookmarkJoinStr +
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
				"        COUNT(*) FILTER (WHERE v.vote = 'upvote') AS upvotes, " +
				"        COUNT(*) FILTER (WHERE v.vote = 'downvote') AS downvotes " +
				"    FROM Votes v" +
				"    GROUP BY recipeid " +
				") v ON r.ID = v.recipeid ";

		List<String> conditions = new ArrayList<>();
		List<Object> params = new ArrayList<>();

		if (recipeFilter.getSearch() != null && !recipeFilter.getSearch().isBlank()) {
			conditions.add("(r.Title ILIKE ? OR r.Description ILIKE ?)");
			params.add('%' + recipeFilter.getSearch() + '%');
			params.add('%' + recipeFilter.getSearch() + '%');
		}

		if (recipeFilter.getCategoryIDs() != null && !recipeFilter.getCategoryIDs().isEmpty()) {
			String placeholder = String.join(",", Collections.nCopies(recipeFilter.getCategoryIDs().size(), "?"));
			String conditionString = String.format("" +
					"EXISTS ( " +
					"    SELECT 1 " +
					"    FROM RecipeCategories rc " +
					"    WHERE rc.RecipeID = r.ID AND rc.CategoryID IN (%s) " +
					"    GROUP BY rc.RecipeID " +
					"    HAVING COUNT(DISTINCT rc.CategoryID) = ? " +
					")", placeholder);

			conditions.add(conditionString);
			params.addAll(recipeFilter.getCategoryIDs());
			params.add(recipeFilter.getCategoryIDs().size());
		}

		if (recipeFilter.getUserID() != null) {
			conditions.add("r.UserID = ?");
			params.add(recipeFilter.getUserID());
		}

		if (recipeFilter.getBookmarkedBy() != null) {
			conditions.add("b.UserID = ?");
			params.add(recipeFilter.getBookmarkedBy());
		}

		if (!conditions.isEmpty()) {
			sql += " WHERE " + String.join(" AND ", conditions) + " ";
		}

		if (recipeFilter.getRecipeSortMethod() != null) {
			sql += " " + recipeFilter.getRecipeSortMethod().toSQLString() + " ";
		}

		if (recipeFilter.getLimit() != null) {
			sql += " LIMIT ? ";
			params.add(recipeFilter.getLimit());
		}

		if (recipeFilter.getOffset() != null) {
			sql += "OFFSET ?";
			params.add(recipeFilter.getOffset());
		}

		return jdbcTemplate.query(sql, this::mapRowToRecipe, params.toArray());
	}

	@Override
	public Long getTotalCount(RecipeFilter recipeFilter) {
		String sql = "" +
				"SELECT COUNT(r.ID) as count " +
				"FROM Recipes r " +
				"";

		List<String> conditions = new ArrayList<>();
		List<Object> params = new ArrayList<>();

		if (recipeFilter.getSearch() != null && !recipeFilter.getSearch().isEmpty()) {
			conditions.add("r.Title ILIKE ? OR r.Description ILIKE ?");
			params.add('%' + recipeFilter.getSearch() + '%');
			params.add('%' + recipeFilter.getSearch() + '%');
		}

		if (recipeFilter.getCategoryIDs() != null && !recipeFilter.getCategoryIDs().isEmpty()) {
			String placeholder = String.join(",", Collections.nCopies(recipeFilter.getCategoryIDs().size(), "?"));
			String conditionString = String.format("" +
					"EXISTS ( " +
					"    SELECT 1 " +
					"    FROM RecipeCategories rc " +
					"    WHERE rc.RecipeID = r.ID AND rc.CategoryID IN (%s) " +
					"    GROUP BY rc.RecipeID " +
					"    HAVING COUNT(DISTINCT rc.CategoryID) = ? " +
					")", placeholder);

			conditions.add(conditionString);
			params.addAll(recipeFilter.getCategoryIDs());
			params.add(recipeFilter.getCategoryIDs().size());
		}

		if (!conditions.isEmpty()) {
			sql += " WHERE " + String.join(" AND ", conditions);
		}

		return jdbcTemplate.queryForObject(sql, Long.class, params.toArray());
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
