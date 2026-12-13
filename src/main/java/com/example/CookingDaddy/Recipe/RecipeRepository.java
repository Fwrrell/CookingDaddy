package com.example.CookingDaddy.Recipe;

import java.util.List;

public interface RecipeRepository {
	List<Recipe> findAll(RecipeFilter recipeFilter);
	Long getTotalCount(RecipeFilter recipeFilter);
}
