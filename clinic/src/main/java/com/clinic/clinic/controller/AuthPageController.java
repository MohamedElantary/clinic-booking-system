
package com.clinic.clinic.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.clinic.clinic.Service.RegistrationService;
import com.clinic.clinic.dto.RegisterRequest;
import com.clinic.clinic.exception.DuplicateResourceException;

import jakarta.validation.Valid;

@Controller
public class AuthPageController {

    private final RegistrationService registrationService;

    public AuthPageController(RegistrationService registrationService) {
        this.registrationService = registrationService;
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
    public String register(
            @Valid @ModelAttribute("register") RegisterRequest request,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            return "register/register";
        }

        try {
            registrationService.registerPatient(request);

        } catch (DuplicateResourceException e) {
            model.addAttribute("error", "الإيميل مستخدم بالفعل، من فضلك استخدم إيميل آخر.");
            return "register/register";
        }

        return "redirect:/login?registered";
    }
}
