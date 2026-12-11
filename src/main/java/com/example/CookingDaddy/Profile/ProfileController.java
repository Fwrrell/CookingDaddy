package com.example.CookingDaddy.Profile;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.autoconfigure.WebMvcProperties.Apiversion.Use;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.CookingDaddy.Category.JdbcCategoryRepository;
import com.example.CookingDaddy.Recipe.JdbcRecipeContentRepository;
import com.example.CookingDaddy.User.JdbcUserRepository;
import com.example.CookingDaddy.User.User;
import com.example.CookingDaddy.User.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
public class ProfileController {

  @Autowired
  UserService userService;

  @Autowired
  JdbcRecipeContentRepository jdbcRecipeContentRepository;

  @Autowired
  JdbcUserRepository jdbcUserRepository;

  @Autowired
  JdbcCategoryRepository jdbcCategoryRepository;

  @GetMapping("/profile")
  public String profileView() {
    return "redirect:/profile/user-data";
  }

  @GetMapping("/profile/user-data")
  public String userDataView(Model model,HttpSession session) {
    String username=(String)session.getAttribute("username");
    if(username==null){
      return  "redirect:/login";
    }
    User user=userService.getUser(username).orElseThrow();
    Integer recipecount=jdbcRecipeContentRepository.count(user.getId());
    model.addAttribute("user",user);
     model.addAttribute("recipeCount",recipecount);
     model.addAttribute("favoriteCategories",jdbcCategoryRepository.findCategoriesTOP(user.getId()));

    return "profile/user-data";

  }

  @PostMapping("/profile/user-data")
  public String updateprofile(@RequestParam("name") String name,@RequestParam("username") String username,@RequestParam("email") String email,@RequestParam("location") String location,@RequestParam("bio") String bio,HttpSession session){
    String usernameLama=(String)session.getAttribute("username");
    if(usernameLama==null){
      return  "redirect:/login";
    }
    User user=userService.getUser(usernameLama).orElseThrow();
      jdbcUserRepository.updateProfile(user.getId(), name, username, email, location, bio);
      session.setAttribute("username", username);
      return  "redirect:/profile/user-data";
  }
 

  @GetMapping("/profile/my-recipes")
  public String myRecipesView(Model model ,HttpSession session) {
     String username=(String)session.getAttribute("username");
    if(username==null){
      return  "redirect:/login";
    }
      User user=userService.getUser(username).orElseThrow();
     Integer recipecount=jdbcRecipeContentRepository.count(user.getId());
     model.addAttribute("recipeCount",recipecount);
    return "profile/my-recipes";
  }
}
