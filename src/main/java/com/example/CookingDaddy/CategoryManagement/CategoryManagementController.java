package com.example.CookingDaddy.CategoryManagement;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.CookingDaddy.Category.JdbcCategoryRepository;
import com.example.CookingDaddy.User.Role;
import com.example.CookingDaddy.User.User;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class CategoryManagementController {

    @Autowired
    private JdbcCategoryRepository jdbcCategoryRepository;

    @Autowired
    private CategoryManagementService categoryManagementService;

    @Autowired
    private JdbcCategoryTotalRecipeRepository jdbcCategoryTotalRecipeRepository;

    @GetMapping("/category-management")
    public String categorymanagementView(@RequestParam(required = false) Integer page,
            @RequestParam(required = false) String filter,
            @RequestParam(required = false) String sort,
            HttpSession httpSession,
            Model model) {

        Integer userID = (Integer) httpSession.getAttribute("userID");
        String username = (String) httpSession.getAttribute("username");
        String userEmail = (String) httpSession.getAttribute("userEmail");
        Role userRole = (Role) httpSession.getAttribute("userRole");

        if (userID == null || userRole != Role.admin) {
            return "redirect:/login";
        }

        model.addAttribute("username", username);
        model.addAttribute("email", userEmail);

        String key = (filter == null) ? "" : filter;

        if (page == null) {
            page = 1;
        }

        if (sort == null) {
            sort = "Asc name";
        }

        int totalUser = jdbcCategoryRepository.countTotalCategory(key);
        int totalPage = (int) Math.ceil((double) totalUser / 4);
        int currentPage = (page < 1 || page > totalPage) ? 1 : page;
        int start = (currentPage - 1) * 4;

        List<CategoryTotalRecipe> categories = jdbcCategoryTotalRecipeRepository.countCategoryTotalRecipe();

        List<CategoryBar> categoriesBar = new ArrayList<>();

        int totalRecipeWithCategoty = jdbcCategoryTotalRecipeRepository.countAllRecipesWithCategory();

        for (CategoryTotalRecipe categoryTotalRecipe : categories) {
            int height = (int) (Math
                    .round((double) categoryTotalRecipe.getTotalRecipe() * 100 / (double) totalRecipeWithCategoty));
            CategoryBar categoryBar = new CategoryBar(categoryTotalRecipe.getName(),
                    categoryTotalRecipe.getTotalRecipe(),
                    height);

            categoriesBar.add(categoryBar);
        }

        model.addAttribute("categories", jdbcCategoryRepository.show(key, sort, start, 4));

        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPage", totalPage);
        model.addAttribute("filter", key);
        model.addAttribute("sort", sort);
        model.addAttribute("categoriesData", categoriesBar);

        return "Admin/CategoryManagement";
    }

    @PostMapping("/category-management/addcategory")
    public String addCategory(@RequestParam(required = false) String name, HttpSession httpSession,
            RedirectAttributes redirectAttributes) {
        Integer userID = (Integer) httpSession.getAttribute("userID");
        Role userRole = (Role) httpSession.getAttribute("userRole");

        if (userID == null || userRole != Role.admin) {
            return "redirect:/login";
        }

        boolean addCategorySuccess = categoryManagementService.addCategory(name);
        if (addCategorySuccess) {
            redirectAttributes.addFlashAttribute("success", "Data category berhasil ditambahkan");
        } else {
            redirectAttributes.addFlashAttribute("error", "Data category tidak berhasil ditambahkan");
        }

        return "redirect:/admin/category-management";
    }

    @PostMapping("/category-management/deletecategory/{name}")
    public String deleteCategory(@PathVariable String name, HttpSession httpSession,
            RedirectAttributes redirectAttributes) {
        Integer userID = (Integer) httpSession.getAttribute("userID");
        Role userRole = (Role) httpSession.getAttribute("userRole");

        if (userID == null || userRole != Role.admin) {
            return "redirect:/login";
        }
        boolean deleteCategory = categoryManagementService.deleteCategory(name);

        if (deleteCategory) {
            redirectAttributes.addFlashAttribute("success", "Data Category berhasil dihapus");
        } else {
            redirectAttributes.addFlashAttribute("error", "Data Category gagal dihapus");
        }

        return "redirect:/admin/category-management";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
		return "redirect:/login";
    }
}
