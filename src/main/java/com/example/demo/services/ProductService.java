package com.example.demo.services;

import com.example.demo.entities.Product;
import com.example.demo.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> searchProducts(String q, Double minPrice, Double maxPrice, boolean discountOnly) {
    String text = q == null || q.isBlank() ? null : q.trim();
    return productRepository.search(text, minPrice, maxPrice, discountOnly);
}

    public Product getProductById(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Товар не найден"));
    }

    public Product saveProduct(Product product) {
        if (product.getDiscountPercent() == null) {
            product.setDiscountPercent(0.0);
        }
        if (product.getDiscountFlat() == null) {
            product.setDiscountFlat(0.0);
        }
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}
