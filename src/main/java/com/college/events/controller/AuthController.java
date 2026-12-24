package com.college.events.controller;

import com.college.events.dto.SignupForm;
import com.college.events.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles Login and Student Sign-Up pages.
 */
@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/signup")
    public String signupPage(Model model) {
        model.addAttribute("signupForm", new SignupForm());
        return "signup";
    }

    @PostMapping("/signup")
    public String processSignup(@Valid @ModelAttribute("signupForm") SignupForm form,
                                BindingResult result,
                                RedirectAttributes redirectAttributes) {
        // Check password confirmation match
        if (form.getPassword() != null && form.getConfirmPassword() != null
                && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "error.confirmPassword", "Passwords do not match.");
        }

        // Check duplicate email
        if (form.getEmail() != null && !form.getEmail().isBlank() && userService.emailExists(form.getEmail())) {
            result.rejectValue("email", "error.email", "An account with this email already exists.");
        }

        if (result.hasErrors()) {
            return "signup";
        }

        userService.registerStudent(form);
        redirectAttributes.addFlashAttribute("successMessage",
                "Account created successfully! Please log in with your email and password.");
        return "redirect:/login";
    }
}
