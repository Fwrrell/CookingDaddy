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
import com.example.CookingDaddy.Recipe.RecipeSortMethod;
import com.example.CookingDaddy.User.Role;

import jakarta.servlet.http.HttpSession;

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
			@RequestParam(name = "titleFilter", required = false) String titleFilter,
			@RequestParam(name = "categoryFilters", required = false) List<Integer> categoryFilters,
			@RequestParam(name = "chosenSortMethod", required = false) RecipeSortMethod chosenSortMethod,
			@RequestParam(name = "page", required = false, defaultValue = "1") Integer page,
			HttpSession httpSession) {
        Integer userID = (Integer) httpSession.getAttribute("userID");
        Role userRole = (Role) httpSession.getAttribute("userRole");

		if (userID == null || userRole != Role.user) {
			return "redirect:/login";
		}

		try {
			model.addAttribute("categories", categoryService.findAll());
		} catch (Exception e) {
			model.addAttribute("categories", null);
		}


		page = Math.max(page, 1);
		model.addAttribute("currentPage", page);
		model.addAttribute("titleFilter", titleFilter);
		model.addAttribute("categoryFilters", categoryFilters);
		model.addAttribute("chosenSortMethod", (chosenSortMethod != null) ? chosenSortMethod :  RecipeSortMethod.NEWEST);
		model.addAttribute("sortMethods", RecipeSortMethod.values());

		try {
			List<Recipe> recipes = recipeService.findAll(
					titleFilter,
					categoryFilters,
					RECIPES_PER_PAGE,
					(page - 1) * RECIPES_PER_PAGE,
					chosenSortMethod);
			model.addAttribute("recipes", recipes);

			long totalRecipeCount = recipeService.getTotalCount(titleFilter, categoryFilters);
			String nRecipeString = totalRecipeCount + "";
			model.addAttribute("recipeAmountString", nRecipeString);
			model.addAttribute("totalPages", (int) Math.ceil((double) totalRecipeCount / RECIPES_PER_PAGE));

		} catch (Exception e) {
			System.err.println(e.getMessage());
			model.addAttribute("recipes", null);
		}

		return "explore";
	}
}
