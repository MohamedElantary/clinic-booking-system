
package com.clinic.clinic.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.clinic.clinic.Service.UserService;
import com.clinic.clinic.dto.RegisterRequest;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.model.User;

import jakarta.validation.Valid;

@Controller
public class AuthPageController {

    private final UserService userService;

    public AuthPageController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("register", new RegisterRequest());
        return "register/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("register") RegisterRequest request,
                           BindingResult result,
                           Model model) {

        if (result.hasErrors()) {
            return "register/register";
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRole(User.Role.PATIENT);

        try {
            userService.addUser(user);
        } catch (DuplicateResourceException e) {
            model.addAttribute("error", e.getMessage());
            return "register/register";
        }

        return "redirect:/login?registered";
    }
}
