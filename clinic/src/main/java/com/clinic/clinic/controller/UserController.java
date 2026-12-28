package com.clinic.clinic.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.clinic.clinic.Service.UserService;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.model.User;
import com.clinic.clinic.validation.OnCreate;

import jakarta.validation.Valid;

@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // 1. عرض كل المستخدمين
    @GetMapping("/users")
    public String findAll(Model model) {
        List<User> users = userService.findAll();
        model.addAttribute("users", users);
        return "users";
    }

    // 2. فتح نموذج إضافة مستخدم
    @GetMapping("/users/add")
    public String showAddForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("roles", User.Role.values());
        return "add-user";
    }

    // 3. حفظ المستخدم الجديد
    @PostMapping("/users/save")
    public String addUser(@Validated(OnCreate.class) @ModelAttribute("user") User user,
                          BindingResult result,
                          Model model) {

        if (result.hasErrors()) {
            model.addAttribute("roles", User.Role.values());
            return "add-user";
        }

        try {
            userService.addUser(user);
        } catch (DuplicateResourceException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("roles", User.Role.values());
            return "add-user";
        }
        return "redirect:/users";
    }

    // 4. فتح نموذج تعديل المستخدم
    @GetMapping("/users/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        User user = userService.findById(id);
        model.addAttribute("user", user);
        model.addAttribute("roles", User.Role.values());
        return "edit-user";
    }

    // 5. حفظ التعديلات
    @PostMapping("/users/update/{id}")
    public String updateUser(@PathVariable Long id,
                             @Valid @ModelAttribute("user") User updatedUser,
                             BindingResult result,
                             Model model) {

        if (result.hasErrors()) {
            updatedUser.setId(id);
            model.addAttribute("roles", User.Role.values());
            return "edit-user";
        }

        try {
            userService.updateUser(id, updatedUser);
        } catch (DuplicateResourceException e) {
            updatedUser.setId(id);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("roles", User.Role.values());
            return "edit-user";
        }
        return "redirect:/users";
    }

    // 6. حذف المستخدم
    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
        } catch (DuplicateResourceException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (ResourceNotFoundException e) {
            // اتحذف قبل كده
        }
        return "redirect:/users";
    }
}