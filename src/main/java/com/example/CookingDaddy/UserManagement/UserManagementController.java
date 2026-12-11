package com.example.CookingDaddy.UserManagement;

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

import com.example.CookingDaddy.User.JdbcUserRepository;
import com.example.CookingDaddy.User.User;

@Controller 
@RequestMapping("/admin")
public class UserManagementController {

    @Autowired
    private JdbcUserRepository jdbcUserRepository;

    @Autowired
    private UserManagementService userManagementService;

    @GetMapping("/usermanagement")
    public String usermanagement(Model model) {

        List<User> users = jdbcUserRepository.getAllUsers();

        model.addAttribute("users", users);

        return "Admin/UserManagement";
    }

    @PostMapping("/usermanagement/deleteuser/{email}")
    public String deleteUser(@PathVariable String email, RedirectAttributes redirectAttributes) {
        if (email.equals("admin@gmail.com")) {
            redirectAttributes.addFlashAttribute("error", "Tidak dapat menghapus data user yang dipilih");
            return "redirect:/admin/usermanagement";
        }

        boolean deleteUser = userManagementService.deleteUser(email);

        if (deleteUser) {
            redirectAttributes.addFlashAttribute("success", "Data user berhasil dihapus");
        } else {
            redirectAttributes.addFlashAttribute("error", "Data user tidak berhasil dihapus");
        }

        return "redirect:/admin/usermanagement";
    }

    @PostMapping("/usermanagement/adduser")
    public String addUser(@RequestParam String username,
                          @RequestParam String email, 
                          @RequestParam String fullname,
                          @RequestParam String role,
                          RedirectAttributes redirectAttributes) {
                            
        boolean addUserSuccess = userManagementService.addUser(username, email, fullname, role);

        if (addUserSuccess) {
            redirectAttributes.addFlashAttribute("success", "Data User berhasil ditambahkan");
        } else {
            redirectAttributes.addFlashAttribute("error", "Data user tidak berhasil ditambahkan");
        }
                
        return "redirect:/admin/usermanagement";
    }
}
