package com.example.CookingDaddy.Explore;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.CookingDaddy.Category.CategoryService;
import com.example.CookingDaddy.Recipe.Recipe;
import com.example.CookingDaddy.Recipe.RecipeService;

@Controller
public class ExploreController {
	@Autowired
	private CategoryService categoryService;

	@Autowired
	private RecipeService recipeService;

	private static final int RECIPES_PER_PAGE = 6;

	@GetMapping("/explore")
	public String exploreView(
			Model model,
			@RequestParam(name = "filter", required = false) String filter,
			@RequestParam(name = "categoryFilters", required = false) List<Integer> categoryFilters,
			@RequestParam(name = "page", required = false, defaultValue = "1") Integer page) {
		try {
			model.addAttribute("categories", categoryService.findAll());
		} catch (Exception e) {
			model.addAttribute("categories", null);
		}

		try {
			List<Recipe> recipes = recipeService.findAll(filter, categoryFilters, RECIPES_PER_PAGE, page - 1);
			model.addAttribute("recipes", recipes);

			long totalRecipeCount = recipeService.getTotalCount(filter, categoryFilters);
			String nRecipeString = totalRecipeCount + " " + ((totalRecipeCount == 1) ? "Recipe" : "Recipes");
			model.addAttribute("recipeAmountString", nRecipeString);

			model.addAttribute("currentPage", page);
			model.addAttribute("totalPages", Math.ceil((double)totalRecipeCount / RECIPES_PER_PAGE));
			model.addAttribute("categoryFilters", categoryFilters);
		} catch (Exception e) {
			System.err.println(e.getMessage());
			model.addAttribute("recipes", null);
		}

		return "explore";
	}
}
