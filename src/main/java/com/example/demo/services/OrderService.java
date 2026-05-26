package com.example.demo.services;

import com.example.demo.entities.Order;
import com.example.demo.entities.OrderItem;
import com.example.demo.entities.Product;
import com.example.demo.repositories.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public List<Order> searchOrders(Long userId, String productName, Double minTotal, Double maxTotal) {
    String text = productName == null || productName.isBlank() ? null : productName.trim();
    return orderRepository.search(userId, text, minTotal, maxTotal);
}

    public Order getById(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Заказ не найден"));
    }

    @Transactional
    public Order createOrder(Order order) {
        double totalSum = 0.0;
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            double price = product.getPrice() == null ? 0.0 : product.getPrice();
            double finalPrice = price;
            if (product.getDiscountPercent() != null && product.getDiscountPercent() > 0) {
                finalPrice = price * (1 - product.getDiscountPercent() / 100);
            } else if (product.getDiscountFlat() != null && product.getDiscountFlat() > 0) {
                finalPrice = Math.max(0, price - product.getDiscountFlat());
            }
            int quantity = item.getQuantity() == null ? 1 : item.getQuantity();
            totalSum += finalPrice * quantity;
            item.setOrder(order);
        }
        order.setTotalSum(totalSum);
        return orderRepository.save(order);
    }

    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }
}
