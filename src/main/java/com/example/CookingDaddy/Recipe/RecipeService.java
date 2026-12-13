package com.example.CookingDaddy.Recipe;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RecipeService {
	@Autowired
	private RecipeRepository recipeRepository;

	public List<Recipe> findAll(String search, List<Integer> categoryFilters, int limit, int offset, RecipeSortMethod recipeSortMethod) {
		return recipeRepository.findAll(new RecipeFilter(search, categoryFilters, limit, offset, recipeSortMethod));
	}

	public Long getTotalCount(String search, List<Integer> categoryFilters) {
		RecipeFilter recipeFilter = new RecipeFilter();
		recipeFilter.setSearch(search);
		recipeFilter.setCategoryIDs(categoryFilters);
		return recipeRepository.getTotalCount(recipeFilter);
	}
	
}
