package com.example.assetmp.controller;

import com.example.assetmp.dto.UserRegistrationForm;
import com.example.assetmp.exception.DuplicateUsernameException;
import com.example.assetmp.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(@ModelAttribute UserRegistrationForm form) {
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute UserRegistrationForm form,
            BindingResult result) {

        if (!form.getPassword().equals(form.getPasswordConfirm())) {
            result.rejectValue("passwordConfirm", "PasswordMatch.userRegistrationForm.passwordConfirm");
        }

        if (result.hasErrors()) {
            return "register";
        }

        try {
            userService.register(form.getUsername(), form.getPassword());
        } catch (DuplicateUsernameException e) {
            result.rejectValue("username", "Duplicate.userRegistrationForm.username");
            return "register";
        }

        return "redirect:/login?registered";
    }
}
