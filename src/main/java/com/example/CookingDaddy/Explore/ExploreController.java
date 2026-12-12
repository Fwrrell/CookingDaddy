package com.example.CookingDaddy.Explore;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.CookingDaddy.Category.CategoryService;
import com.example.CookingDaddy.Recipe.Recipe;
import com.example.CookingDaddy.Recipe.RecipeService;

@Controller
public class ExploreController {
	@Autowired
	private CategoryService categoryService;

	@Autowired
	private RecipeService recipeService;

	@GetMapping("/explore")
	public String exploreView(Model model) {
		try {
			model.addAttribute("categories", categoryService.findAll());
		} catch (Exception e) {
			model.addAttribute("categories", null);
		}

		try {
			List<Recipe> recipes = recipeService.findAll();
			model.addAttribute("recipes", recipes);

			String nRecipeString = recipes.size() +
				" " +
				((recipes.size() == 1) ? "Recipe" : "Recipes");

			model.addAttribute("nRecipeString", nRecipeString);
		} catch (Exception e) {
			System.err.println(e.getMessage());
			model.addAttribute("recipes", null);
		}
		return "explore";
	}
}
