package com.example.CookingDaddy.Explore;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.CookingDaddy.Category.CategoryService;
import com.example.CookingDaddy.Recipe.JdbcRecipeContentRepository;
import com.example.CookingDaddy.Recipe.Recipe;
import com.example.CookingDaddy.Recipe.RecipeFilter;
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

	@Autowired
	private  JdbcRecipeContentRepository jdbcRecipeContentRepository;

	private static final int RECIPES_PER_PAGE = 6;

	@GetMapping("/explore")
	public String exploreView(
			Model model,
			@RequestParam(name = "search", required = false) String search,
			@RequestParam(name = "categoryFilters", required = false) List<Integer> categoryFilters,
			@RequestParam(name = "chosenSortMethod", required = false, defaultValue = "NEWEST") RecipeSortMethod chosenSortMethod,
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
		model.addAttribute("search", search);
		model.addAttribute("categoryFilters", categoryFilters);
		model.addAttribute("chosenSortMethod", (chosenSortMethod != null) ? chosenSortMethod :  RecipeSortMethod.NEWEST);
		model.addAttribute("sortMethods", RecipeSortMethod.values());
		model.addAttribute("recipeCount", jdbcRecipeContentRepository.count(userID));

		try {
			RecipeFilter recipeFilter = new RecipeFilter();
			recipeFilter.setSearch(search);
			recipeFilter.setCategoryIDs(categoryFilters);
			recipeFilter.setLimit(RECIPES_PER_PAGE);
			recipeFilter.setOffset((page - 1) * RECIPES_PER_PAGE);
			recipeFilter.setRecipeSortMethod(chosenSortMethod);
			List<Recipe> recipes = recipeService.findAll(recipeFilter);
			model.addAttribute("recipes", recipes);

			long totalRecipeCount = recipeService.getTotalCount(search, categoryFilters);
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
