package com.example.demo.controllers;

import com.example.demo.dto.OrderCreateDTO;
import com.example.demo.entities.Order;
import com.example.demo.entities.User;
import com.example.demo.mappers.OrderMapper;
import com.example.demo.services.OrderService;
import com.example.demo.services.ProductService;
import com.example.demo.services.TestDataService;
import com.example.demo.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    private final ProductService productService;
    private final UserService userService;
    private final OrderMapper orderMapper;
    private final TestDataService testDataService;

    @GetMapping
    public String showOrdersPage(@RequestParam(required = false) String productName,
                                 @RequestParam(required = false) Double minSum,
                                 @RequestParam(required = false) Double maxSum,
                                 @RequestParam(required = false) Long userId,
                                 Model model) {
        model.addAttribute("ordersAttribute", orderMapper.toDtoList(orderService.searchOrders(userId, productName, minSum, maxSum)));
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("productName", productName);
        model.addAttribute("minSum", minSum);
        model.addAttribute("maxSum", maxSum);
        model.addAttribute("userId", userId);
        model.addAttribute("adminPage", true);
        return "orders-list";
    }

    @GetMapping("/my")
    public String showMyOrders(@RequestParam(required = false) String productName,
                               @RequestParam(required = false) Double minSum,
                               @RequestParam(required = false) Double maxSum,
                               Authentication authentication,
                               Model model) {
        User user = userService.getByEmail(authentication.getName());
        model.addAttribute("ordersAttribute", orderMapper.toDtoList(orderService.searchOrders(user.getId(), productName, minSum, maxSum)));
        model.addAttribute("productName", productName);
        model.addAttribute("minSum", minSum);
        model.addAttribute("maxSum", maxSum);
        model.addAttribute("adminPage", false);
        return "orders-list";
    }

    @GetMapping("/fragments")
    public String orderCards(@RequestParam(required = false) String productName,
                             @RequestParam(required = false) Double minSum,
                             @RequestParam(required = false) Double maxSum,
                             @RequestParam(required = false) Long userId,
                             @RequestParam(defaultValue = "false") boolean onlyMine,
                             Authentication authentication,
                             Model model) {
        Long currentUserId = null;
        if (onlyMine) {
            currentUserId = userService.getByEmail(authentication.getName()).getId();
        } else if (userId != null) {
            currentUserId = userId;
        }
        model.addAttribute("ordersAttribute", orderMapper.toDtoList(orderService.searchOrders(currentUserId, productName, minSum, maxSum)));
        return "fragments/order-cards :: content";
    }

    @GetMapping("/create")
    public String showCreateOrderForm(Model model) {
        model.addAttribute("orderCreateDto", new OrderCreateDTO());
        model.addAttribute("products", productService.getAllProducts());
        return "create-order";
    }

    @PostMapping("/create")
    public String createOrder(@Valid @ModelAttribute("orderCreateDto") OrderCreateDTO orderCreateDto,
                              BindingResult bindingResult,
                              Authentication authentication,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors() || orderCreateDto.getItems() == null || orderCreateDto.getItems().isEmpty()) {
            if (orderCreateDto.getItems() == null || orderCreateDto.getItems().isEmpty()) {
                bindingResult.rejectValue("items", "empty", "Вы не выбрали ни одного товара");
            }
            model.addAttribute("products", productService.getAllProducts());
            return "create-order";
        }
        User user = userService.getByEmail(authentication.getName());
        Order order = orderMapper.toEntity(orderCreateDto, user.getId());
        orderService.createOrder(order);
        redirectAttributes.addFlashAttribute("message", "Заказ создан");
        return "redirect:/orders/my";
    }

    @PostMapping("/delete/{id}")
    public String deleteOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        orderService.deleteOrder(id);
        redirectAttributes.addFlashAttribute("message", "Заказ удален");
        return "redirect:/orders";
    }

    @PostMapping("/generate")
    public String generate(RedirectAttributes redirectAttributes) {
        testDataService.generatePack();
        redirectAttributes.addFlashAttribute("message", "Тестовые данные добавлены");
        return "redirect:/orders";
    }
}
