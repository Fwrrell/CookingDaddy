package com.example.CookingDaddy.Explore;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.CookingDaddy.Recipe.JdbcRecipeContentRepository;
import com.example.CookingDaddy.User.User;
import com.example.CookingDaddy.User.UserService;
import com.example.CookingDaddy.Category.JdbcCategoryRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class ExploreController {
@Autowired
JdbcRecipeContentRepository jdbcRecipeContentRepository;
@Autowired
JdbcCategoryRepository jdbcCategoryRepository;
@Autowired
UserService userService;

  @GetMapping("/explore")
  public String exploreView(Model model ,HttpSession session) {
    String username=(String)session.getAttribute("username");
    if(username==null){
      return "redirect:/login";
    }
    User user=userService.getUser(username).orElseThrow();
    Integer recipecount=jdbcRecipeContentRepository.count(user.getId());
    model.addAttribute("recipes",jdbcRecipeContentRepository.findall());
    model.addAttribute("categories", jdbcCategoryRepository.findALLcatgeories());
    model.addAttribute("recipeCount",recipecount);
    return "explore";
  }




}
