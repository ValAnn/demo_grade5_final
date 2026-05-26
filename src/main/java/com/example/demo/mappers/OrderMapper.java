package com.example.demo.mappers;

import com.example.demo.dto.OrderCreateDTO;
import com.example.demo.dto.OrderItemDTO;
import com.example.demo.entities.Order;
import com.example.demo.entities.OrderItem;
import com.example.demo.entities.Product;
import com.example.demo.entities.User;
import com.example.demo.repositories.ProductRepository;
import com.example.demo.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderMapper {
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderCreateDTO toDto(Order order) {
        OrderCreateDTO dto = new OrderCreateDTO();
        dto.setId(order.getId());
        dto.setTotalSum(order.getTotalSum());
        if (order.getUser() != null) {
            dto.setUserId(order.getUser().getId());
            dto.setUserName(order.getUser().getUsername());
            dto.setUserEmail(order.getUser().getEmail());
        }
        List<OrderItemDTO> items = new ArrayList<>();
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                OrderItemDTO itemDto = new OrderItemDTO();
                itemDto.setQuantity(item.getQuantity());
                if (item.getProduct() != null) {
                    itemDto.setProductId(item.getProduct().getId());
                    itemDto.setProductName(item.getProduct().getName());
                }
                items.add(itemDto);
            }
        }
        dto.setItems(items);
        return dto;
    }

    public List<OrderCreateDTO> toDtoList(List<Order> orders) {
        List<OrderCreateDTO> result = new ArrayList<>();
        for (Order order : orders) {
            result.add(toDto(order));
        }
        return result;
    }

    public Order toEntity(OrderCreateDTO dto, Long currentUserId) {
        Order order = new Order();
        order.setId(dto.getId());
        Long userId = currentUserId != null ? currentUserId : dto.getUserId();
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        order.setUser(user);
        List<OrderItem> items = new ArrayList<>();
        if (dto.getItems() != null) {
            for (OrderItemDTO itemDto : dto.getItems()) {
                Product product = productRepository.findById(itemDto.getProductId()).orElseThrow(() -> new IllegalArgumentException("Товар не найден"));
                OrderItem item = new OrderItem();
                item.setProduct(product);
                item.setQuantity(itemDto.getQuantity());
                item.setOrder(order);
                items.add(item);
            }
        }
        order.setItems(items);
        return order;
    }
}
