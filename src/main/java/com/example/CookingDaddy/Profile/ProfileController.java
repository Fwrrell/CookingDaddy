package com.example.CookingDaddy.Profile;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.autoconfigure.WebMvcProperties.Apiversion.Use;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.CookingDaddy.Category.JdbcCategoryRepository;
import com.example.CookingDaddy.Recipe.JdbcBookmarkRepository;
import com.example.CookingDaddy.Recipe.JdbcRecipeContentRepository;
import com.example.CookingDaddy.Recipe.Recipe;
import com.example.CookingDaddy.Recipe.RecipeFilter;
import com.example.CookingDaddy.User.JdbcUserRepository;
import com.example.CookingDaddy.User.User;
import com.example.CookingDaddy.User.UserService;
import com.example.CookingDaddy.Recipe.RecipeService;
import com.example.CookingDaddy.Recipe.RecipeSortMethod;

import jakarta.servlet.http.HttpSession;

@Controller
public class ProfileController {

  @Autowired
  UserService userService;


  @Autowired
  private RecipeService recipeService;

  @Autowired
  JdbcRecipeContentRepository jdbcRecipeContentRepository;

  @Autowired
  JdbcUserRepository jdbcUserRepository;

  @Autowired
  JdbcCategoryRepository jdbcCategoryRepository;

  @Autowired
  JdbcBookmarkRepository jdbcBookmarkRepository;

  @GetMapping("/profile")
  public String profileView() {
    return "redirect:/profile/user-data";
  }

  @GetMapping("/profile/user-data")
  public String userDataView(Model model, HttpSession session) {
    String username = (String) session.getAttribute("username");
    if (username == null) {
      return "redirect:/login";
    }
    User user = userService.getUser(username).orElseThrow();
    Integer recipecount = jdbcRecipeContentRepository.count(user.getId());
    model.addAttribute("user", user);
    model.addAttribute("recipeCount", recipecount);
    model.addAttribute("favoriteCategories", jdbcCategoryRepository.findCategoriesTOP(user.getId()));
    model.addAttribute("bookmarkCount", jdbcBookmarkRepository.showallbookmark(user.getId()).size());
    return "profile/user-data";

  }

  @PostMapping("/profile/user-data")
  public String updateprofile(@RequestParam("name") String name, @RequestParam("username") String username,
      @RequestParam("email") String email, @RequestParam("location") String location, @RequestParam("bio") String bio,
      HttpSession session) {
    String usernameLama = (String) session.getAttribute("username");
    if (usernameLama == null) {
      return "redirect:/login";
    }
    User user = userService.getUser(usernameLama).orElseThrow();
    jdbcUserRepository.updateProfile(user.getId(), name, username, email, location, bio);
    session.setAttribute("username", username);
    return "redirect:/profile/user-data";
  }

  @GetMapping("/profile/my-recipes")
  public String myRecipesView(
            Model model,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "chosenSortMethod", required = false, defaultValue = "NEWEST") RecipeSortMethod chosenSortMethod,
            HttpSession session) {
    String username = (String) session.getAttribute("username");
	Integer userID = (Integer) session.getAttribute("userID");
    if (username == null) {
      return "redirect:/login";
    }
    User user = userService.getUser(username).orElseThrow();
    Integer recipecount = jdbcRecipeContentRepository.count(user.getId());

	RecipeFilter recipeFilter = new RecipeFilter();
	recipeFilter.setSearch(search);
	recipeFilter.setRecipeSortMethod(chosenSortMethod);
	recipeFilter.setUserID(userID);
    List<Recipe> recipes = recipeService.findAll(recipeFilter);
    for(Recipe recipe: recipes){
      recipe.setCategories(jdbcCategoryRepository.findCategoriesByRecipeId(recipe.getID()));
    }
    List<Recipe> bookmark=jdbcBookmarkRepository.showallbookmark(user.getId());

    for(Recipe recipe: bookmark){
      recipe.setCategories(jdbcCategoryRepository.findCategoriesByRecipeId(recipe.getID()));
    }
    model.addAttribute("search", search);
    model.addAttribute("chosenSortMethod", (chosenSortMethod != null) ? chosenSortMethod :  RecipeSortMethod.NEWEST);
    model.addAttribute("sortMethods", RecipeSortMethod.values());
    model.addAttribute("recipes", recipes);
    model.addAttribute("recipeCount", recipecount);
    model.addAttribute("bookmarkCount", jdbcBookmarkRepository.showallbookmark(user.getId()).size());
    model.addAttribute("showbookamrk",bookmark);
    return "profile/my-recipes";
  }

  @GetMapping("/profile/bookmark")
  public String bookmark(
            Model model,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "chosenSortMethod", required = false, defaultValue = "NEWEST") RecipeSortMethod chosenSortMethod,
            HttpSession session) {
    String username = (String) session.getAttribute("username");
	Integer userID = (Integer) session.getAttribute("userID");
    if (username == null) {
      return "redirect:/login";
    }

    User user = userService.getUser(username).orElseThrow();
	RecipeFilter recipeFilter = new RecipeFilter();
	recipeFilter.setSearch(search);
	recipeFilter.setRecipeSortMethod(chosenSortMethod);
	recipeFilter.setBookmarkedBy(userID);
    List<Recipe> recipes = recipeService.findAll(recipeFilter);

    model.addAttribute("search", search);
    model.addAttribute("chosenSortMethod", (chosenSortMethod != null) ? chosenSortMethod :  RecipeSortMethod.NEWEST);
    model.addAttribute("sortMethods", RecipeSortMethod.values());
    model.addAttribute("bookmarkCount", recipes.size());
    model.addAttribute("recipeCount", jdbcRecipeContentRepository.count(user.getId()));
    model.addAttribute("showbookmark", recipes);

    return "profile/bookmark";

  }
}
