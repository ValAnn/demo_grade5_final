package com.example.demo.controllers;

import com.example.demo.dto.ProductDTO;
import com.example.demo.entities.Product;
import com.example.demo.mappers.ProductMapper;
import com.example.demo.services.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;
    private final ProductMapper productMapper;

    @GetMapping
    public String showProductsPage(@RequestParam(required = false) String name,
                                   @RequestParam(required = false) Double minPrice,
                                   @RequestParam(required = false) Double maxPrice,
                                   @RequestParam(defaultValue = "false") boolean discountOnly,
                                   Model model) {
        model.addAttribute("productsAttribute", productMapper.toDtoList(productService.searchProducts(name, minPrice, maxPrice, discountOnly)));
        model.addAttribute("name", name);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("discountOnly", discountOnly);
        return "products-list";
    }

    @GetMapping("/fragments")
    public String productCards(@RequestParam(required = false) String name,
                               @RequestParam(required = false) Double minPrice,
                               @RequestParam(required = false) Double maxPrice,
                               @RequestParam(defaultValue = "false") boolean discountOnly,
                               Model model) {
        model.addAttribute("productsAttribute", productMapper.toDtoList(productService.searchProducts(name, minPrice, maxPrice, discountOnly)));
        return "fragments/product-cards :: content";
    }

    @GetMapping("/add")
    public String showAddProductForm(Model model) {
        model.addAttribute("productDto", new ProductDTO());
        return "product-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditProductForm(@PathVariable Long id, Model model) {
        model.addAttribute("productDto", productMapper.toDto(productService.getProductById(id)));
        return "product-form";
    }

    @PostMapping("/save")
    public String saveProduct(@Valid @ModelAttribute("productDto") ProductDTO productDto, BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "product-form";
        }
        Product product = productMapper.toEntity(productDto);
        productService.saveProduct(product);
        redirectAttributes.addFlashAttribute("message", "Товар сохранен");
        return "redirect:/products";
    }

    @PostMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.deleteProduct(id);
        redirectAttributes.addFlashAttribute("message", "Товар удален");
        return "redirect:/products";
    }
}
