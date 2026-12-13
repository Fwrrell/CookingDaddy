package com.example.CookingDaddy;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpSession;

@ControllerAdvice
public class GlobalModelAttributes {
  @ModelAttribute("currentUsername")
  public String currentUsername(HttpSession session) {
    return (String) session.getAttribute("username");
  }
}
