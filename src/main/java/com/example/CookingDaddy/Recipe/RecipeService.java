package com.example.CookingDaddy.Recipe;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RecipeService {
	@Autowired
	private RecipeRepository recipeRepository;

	public List<Recipe> findAll(RecipeFilter recipeFilter) {
		return recipeRepository.findAll(recipeFilter);
	}

	public Long getTotalCount(String search, List<Integer> categoryFilters) {
		RecipeFilter recipeFilter = new RecipeFilter();
		recipeFilter.setSearch(search);
		recipeFilter.setCategoryIDs(categoryFilters);
		return recipeRepository.getTotalCount(recipeFilter);
	}
	
}
