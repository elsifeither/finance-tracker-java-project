package com.ivo.financeTracker.controller;

import com.ivo.financeTracker.dto.RegisterRequest;
import com.ivo.financeTracker.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    // ── GET /login ──
    @GetMapping("/login")
    public String loginPage() {
        return "login"; // → templates/login.html
    }

    // ── GET /register ──
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "register"; // → templates/register.html
    }

    // ── POST /register ──
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
                           BindingResult result,
                           Model model) {

        // Check passwords match
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "error.confirmPassword", "Passwords do not match");
        }

        // Check email not already taken
        if (userService.emailExists(request.getEmail())) {
            result.rejectValue("email", "error.email", "An account with this email already exists");
        }

        // Return to register page if there are errors
        if (result.hasErrors()) {
            return "register";
        }

        userService.register(request);

        // Redirect to login with success message
        return "redirect:/login?registered";
    }
}
