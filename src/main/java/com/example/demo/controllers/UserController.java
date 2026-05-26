package com.example.demo.controllers;

import com.example.demo.dto.UserDTO;
import com.example.demo.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("usersAttribute", userService.getAllUsers());
        return "users-list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        UserDTO user = new UserDTO();
        user.setRole("ROLE_USER");
        model.addAttribute("user", user);
        return "user-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("user", userService.getUserById(id));
        return "user-form";
    }

    @PostMapping("/save")
    public String saveUser(@Valid @ModelAttribute("user") UserDTO userDTO, BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (userDTO.getId() == null && (userDTO.getPassword() == null || userDTO.getPassword().length() < 6)) {
            bindingResult.rejectValue("password", "size", "Пароль должен быть не короче 6 символов");
        }
        if (bindingResult.hasErrors()) {
            return "user-form";
        }
        userService.saveUser(userDTO);
        redirectAttributes.addFlashAttribute("message", "Пользователь сохранен");
        return "redirect:/users";
    }

    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.deleteUser(id);
        redirectAttributes.addFlashAttribute("message", "Пользователь удален");
        return "redirect:/users";
    }
}
