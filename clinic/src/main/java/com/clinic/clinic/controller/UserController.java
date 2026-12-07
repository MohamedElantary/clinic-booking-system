
package com.clinic.clinic.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.clinic.clinic.Service.UserService;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.model.User;

@Controller
@RequestMapping ("users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // 1. Get All Users
   @GetMapping({"", "/"})
    public String findAll(Model model) {

        List<User> users = userService.findAll();

        model.addAttribute("users", users);

        return "users";
    }

    // 2. Show Add User Form
    @GetMapping("/add")
    public String showAddForm(Model model) {

        User user = new User();
        
        model.addAttribute("user", user);

        model.addAttribute("roles", User.Role.values());

        return "add-user";
    }

    // 3. Save New User
    @PostMapping("/save")
    public String addUser(@ModelAttribute User user, Model model) {

        try {

            userService.addUser(user);

            return "redirect:/users";

        } catch (DuplicateResourceException e) {

            model.addAttribute("user", new User());
            model.addAttribute("roles", User.Role.values());
            model.addAttribute("error", e.getMessage());

            return "add-user";
        }
    }

    // 4. Show Edit User Form
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {

        User user = userService.findById(id);

        model.addAttribute("user", user);
        model.addAttribute("roles", User.Role.values());

        return "edit-user";
    }

    // 5. Update User
    @PostMapping("/update/{id}")
    public String updateUser(  @PathVariable Long id,  @ModelAttribute User updatedUser, Model model) {

        try {

            userService.updateUser(id, updatedUser);

            return "redirect:/users";

        } catch (DuplicateResourceException e) {

            updatedUser.setId(id);
            model.addAttribute("user", updatedUser);
            model.addAttribute("roles", User.Role.values());  
            model.addAttribute("error", e.getMessage());

            return "edit-user";
        }
    }

    // 6. Delete User
    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id) {

        userService.deleteUser(id);

        return "redirect:/users";
    }
}
