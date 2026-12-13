package com.example.CookingDaddy.Home;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.CookingDaddy.Recipe.Recipe;
import com.example.CookingDaddy.Recipe.RecipeFilter;
import com.example.CookingDaddy.Recipe.RecipeService;

@Controller
public class HomeController {

  @Autowired
  private RecipeService recipeService;

  @GetMapping("/home")
  public String homeView(Model model) {
    try {
      RecipeFilter recipeFilter = new RecipeFilter();
      recipeFilter.setLimit(3);
      recipeFilter.setOffset(0);
      List<Recipe> featuredRecipes = recipeService.findAll(recipeFilter);
      model.addAttribute("featuredRecipes", featuredRecipes);
    } catch (Exception e) {
      model.addAttribute("featuredRecipes", Collections.emptyList());
    }
    return "home";
  }

  @GetMapping("/")
  public String rootRedirect() {
    return "redirect:/home";
  }
}
