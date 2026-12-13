package com.example.CookingDaddy.UserManagement;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.CookingDaddy.User.JdbcUserRepository;
import com.example.CookingDaddy.User.Role;
import com.example.CookingDaddy.User.User;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class UserManagementController {

    @Autowired
    private JdbcUserRepository jdbcUserRepository;

    @Autowired
    private UserManagementService userManagementService;

    @GetMapping("/user-management")
    public String usermanagement(@RequestParam(required = false) Integer page,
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
            sort = "Asc Username";
        }

        int totalUser = jdbcUserRepository.countTotalUsers(key);
        int totalPage = (int) Math.ceil((double) totalUser / 5);
        int currentPage = (page < 1 || page > totalPage) ? 1 : page;
        int start = (currentPage - 1) * 5;

        model.addAttribute("users", jdbcUserRepository.show(key, sort, start, 5));
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPage", totalPage);
        model.addAttribute("filter", key);
        model.addAttribute("sort", sort);

        return "Admin/UserManagement";
    }

    @PostMapping("/user-management/deleteuser/{email}")
    public String deleteUser(@PathVariable String email, HttpSession httpSession,
            RedirectAttributes redirectAttributes) {
        Integer userID = (Integer) httpSession.getAttribute("userID");
        Role userRole = (Role) httpSession.getAttribute("userRole");

        if (userID == null || userRole != Role.admin) {
            return "redirect:/login";
        }

        if (email.equals("admin@gmail.com")) {
            redirectAttributes.addFlashAttribute("error", "Tidak dapat menghapus data user yang dipilih");
            return "redirect:/admin/user-management";
        }

        boolean deleteUser = userManagementService.deleteUser(email);

        if (deleteUser) {
            redirectAttributes.addFlashAttribute("success", "Data user berhasil dihapus");
        } else {
            redirectAttributes.addFlashAttribute("error", "Data user tidak berhasil dihapus");
        }

        return "redirect:/admin/user-management";
    }

    @PostMapping("/user-management/adduser")
    public String addUser(@RequestParam String username,
            @RequestParam String email,
            @RequestParam String fullname,
            @RequestParam String role,
            HttpSession httpSession,
            RedirectAttributes redirectAttributes) {
        Integer userID = (Integer) httpSession.getAttribute("userID");
        Role userRole = (Role) httpSession.getAttribute("userRole");

        if (userID == null || userRole != Role.admin) {
            return "redirect:/login";
        }
        boolean addUserSuccess = userManagementService.addUser(username, email, fullname, role);

        if (addUserSuccess) {
            redirectAttributes.addFlashAttribute("success", "Data User berhasil ditambahkan");
        } else {
            redirectAttributes.addFlashAttribute("error", "Data user tidak berhasil ditambahkan");
        }

        return "redirect:/admin/user-management";
    }
}
