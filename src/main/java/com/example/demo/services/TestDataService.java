package com.example.demo.services;

import com.example.demo.entities.*;
import com.example.demo.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TestDataService {
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void generatePack() {
        User admin = userRepository.findByEmail("admin@test.ru").orElseGet(() -> userRepository.save(new User(null, "Администратор", "admin@test.ru", passwordEncoder.encode("123456"), "ROLE_ADMIN")));
        User client = userRepository.findByEmail("client@test.ru").orElseGet(() -> userRepository.save(new User(null, "Клиент", "client@test.ru", passwordEncoder.encode("123456"), "ROLE_USER")));
        Product p1 = productRepository.save(new Product(null, "Ноутбук", 55000.0, 5.0, 0.0));
        Product p2 = productRepository.save(new Product(null, "Клавиатура", 2500.0, 0.0, 300.0));
        Product p3 = productRepository.save(new Product(null, "Мышь", 1200.0, 0.0, 0.0));
        Product p4 = productRepository.save(new Product(null, "Монитор", 18000.0, 10.0, 0.0));
        Product p5 = productRepository.save(new Product(null, "Флешка", 700.0, 0.0, 50.0));
        createOrder(client, p1, 1);
        createOrder(admin, p2, 2);
        createOrder(client, p3, 3);
        createOrder(admin, p4, 1);
        createOrder(client, p5, 4);
    }

    private void createOrder(User user, Product product, int quantity) {
        Order order = new Order();
        order.setUser(user);
        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(quantity);
        item.setOrder(order);
        order.setItems(List.of(item));
        double price = product.getPrice() == null ? 0.0 : product.getPrice();
        order.setTotalSum(price * quantity);
        orderRepository.save(order);
    }
}
