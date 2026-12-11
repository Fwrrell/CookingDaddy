package com.example.CookingDaddy.Explore;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ExploreController {

  @GetMapping("/explore")
  public String exploreView() {
    return "explore";
  }
}
