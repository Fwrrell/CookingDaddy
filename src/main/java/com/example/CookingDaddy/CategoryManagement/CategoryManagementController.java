package com.example.CookingDaddy.CategoryManagement;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin")
public class CategoryManagementController {
    
    @GetMapping("/categorymanagement")
    public String categorymanagementView(@RequestParam(required = false) Integer page,
            @RequestParam(required = false) String filter,
            @RequestParam(required = false) String sort,
            Model model) {

         String key = (filter == null) ? "" : filter;

        if (page == null) {
            page = 1;
        }

        if (sort == null) {
            sort = "Asc name";
        }

        
        
        return "Admin/CategoryManagement";
    }
}
