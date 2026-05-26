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
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new UserDTO());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") UserDTO user, BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (user.getPassword() == null || user.getPassword().length() < 6) {
            bindingResult.rejectValue("password", "size", "Пароль должен быть не короче 6 символов");
        }
        if (bindingResult.hasErrors()) {
            return "register";
        }
        try {
            userService.register(user);
        } catch (IllegalArgumentException e) {
            bindingResult.rejectValue("email", "exists", e.getMessage());
            return "register";
        }
        redirectAttributes.addFlashAttribute("message", "Регистрация выполнена. Теперь можно войти.");
        return "redirect:/login";
    }
}
