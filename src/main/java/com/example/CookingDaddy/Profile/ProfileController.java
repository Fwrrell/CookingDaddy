package com.example.CookingDaddy.Profile;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ProfileController {

  @GetMapping("/profile")
  public String profileView() {
    return "redirect:/profile/user-data";
  }

  @GetMapping("/profile/user-data")
  public String userDataView() {
    return "profile/user-data";
  }

  @PostMapping("/profile/user-data")
 

  @GetMapping("/profile/my-recipes")
  public String myRecipesView() {
    return "profile/my-recipes";
  }
}
