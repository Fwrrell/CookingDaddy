package com.example.CookingDaddy.User;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import com.example.CookingDaddy.Util.Redirect;

@Controller
public class UserController {
	@Autowired
	private UserService userService;

	@GetMapping("/register")
	public String registerView() {
		return "register";
	}

	@GetMapping("/login")
	public String loginView(Model model) {
		if (!model.containsAttribute("loginForm")) {
			model.addAttribute("loginForm", new LoginForm());
		}

		if (!model.containsAttribute("registerForm")) {
			model.addAttribute("registerForm", new RegistrationForm());
		}
		return "login";
	}

	@PostMapping("/register")
	public String register(
			@Valid @ModelAttribute("registerForm") RegistrationForm form,
			BindingResult bindingResult,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			System.out.println("Pisang");
			System.err.println();
			for (ObjectError e : bindingResult.getAllErrors()) {
				System.err.println(e.getDefaultMessage());
			}
			return Redirect.formWithBindingResult(
					"registerForm",
					"redirect:/login#register",
					form,
					bindingResult,
					redirectAttributes);
		}

		if (!form.getPassword().equals(form.getConfirmPassword())) {
			bindingResult.rejectValue(
					"confirmPassword",
					"PasswordMismatch",
					"Passwords do not match");
			return Redirect.formWithBindingResult(
					"registerForm",
					"redirect:/login#register",
					form,
					bindingResult,
					redirectAttributes);
		}


		try {
			userService.register(form);
			redirectAttributes.addFlashAttribute("registered", true);
			return Redirect.formWithBindingResult(
					"registerForm",
					"redirect:/login",
					form,
					bindingResult,
					redirectAttributes);
		} catch (DuplicateUsernameException e) {
			bindingResult.rejectValue("username", "DuplicateUsername", e.getMessage());
			return Redirect.formWithBindingResult(
					"registerForm",
					"redirect:/login#register",
					form,
					bindingResult,
					redirectAttributes);
		} catch (DuplicateEmailException e) {
			bindingResult.rejectValue("email", "DuplicateEmail", e.getMessage());
			return Redirect.formWithBindingResult(
					"registerForm",
					"redirect:/login#register",
					form,
					bindingResult,
					redirectAttributes);
		} catch (Exception e) {
			System.err.println(e.getMessage());
			return Redirect.formWithBindingResult(
					"registerForm",
					"redirect:/login#register",
					form,
					bindingResult,
					redirectAttributes);
		}
	}

	@PostMapping("/login")
	public String login(
			@Valid @ModelAttribute("loginForm") LoginForm form,
			BindingResult bindingResult,
			HttpSession session,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			return Redirect.formWithBindingResult(
					"loginForm",
					"redirect:/login",
					form,
					bindingResult,
					redirectAttributes);
		}

		Optional<User> user = userService.login(form);

		if (user.isEmpty()) {
			redirectAttributes.addFlashAttribute("error", "Username, email, atau password salah");

			return "redirect:/login";
		}
		
		session.setAttribute("userID", user.get().getId());
		session.setAttribute("username", user.get().getUsername());
		session.setAttribute("userEmail", user.get().getEmail());
		session.setAttribute("userRole", user.get().getRole());

		if (user.get().getRole() == Role.admin) {
			return "redirect:/admin/usermanagement";
		} else {
			return "redirect:/explore";
		}
	}

	@GetMapping("/logout")
	public String logout(HttpSession session) {
		session.removeAttribute("userID");
		session.removeAttribute("username");
		session.removeAttribute("userEmail");
		session.removeAttribute("userRole");
		return "redirect:/login";
	}
}
