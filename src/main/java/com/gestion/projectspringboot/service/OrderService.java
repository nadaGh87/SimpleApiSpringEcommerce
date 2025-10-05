package com.gestion.projectspringboot.service;

import com.gestion.projectspringboot.dto.OrderDto;
import com.gestion.projectspringboot.dto.OrderItemDto;
import com.gestion.projectspringboot.entity.Order;
import com.gestion.projectspringboot.entity.OrderItem;
import com.gestion.projectspringboot.entity.User;
import com.gestion.projectspringboot.repository.OrderRepo;
import com.gestion.projectspringboot.repository.UserRepo;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private final OrderRepo orderRepo;
    private final UserRepo userRepo;
    private final OrderItemService orderItemService;

    public OrderService(OrderRepo orderRepo, UserRepo userRepo, OrderItemService orderItemService) {
        this.orderRepo = orderRepo;
        this.userRepo = userRepo;
        this.orderItemService = orderItemService;
    }

    public OrderDto createOrder(OrderDto orderDto) {
        Optional<User> user = userRepo.findById(orderDto.getUserId());
        if (user.isPresent()) {
            Order order = new Order();
            order.setUser(user.get());
            order.setOrderDate(LocalDateTime.now());
            order = orderRepo.save(order);

            if (orderDto.getOrderItems() != null) {
                for (OrderItemDto itemDto : orderDto.getOrderItems()) {
                    itemDto.setOrderId(order.getId());
                    orderItemService.createOrderItem(itemDto);
                }
            }
            return convertToDto(order);
        }
        return null;
    }

    public List<OrderDto> getAllOrders() {
        return orderRepo.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public OrderDto getOrderById(Long id) {
        return orderRepo.findById(id)
                .map(this::convertToDto)
                .orElse(null);
    }

    public OrderDto updateOrder(Long id, OrderDto orderDto) {
        Optional<Order> optionalOrder = orderRepo.findById(id);
        if (optionalOrder.isPresent()) {
            Order order = optionalOrder.get();
            Optional<User> user = userRepo.findById(orderDto.getUserId());
            if (user.isPresent()) {
                order.setUser(user.get());
                order.setOrderDate(orderDto.getOrderDate());
                order = orderRepo.save(order);
                return convertToDto(order);
            }
        }
        return null;
    }

    public boolean deleteOrder(Long id) {
        if (orderRepo.existsById(id)) {
            orderRepo.deleteById(id);
            return true;
        }
        return false;
    }

    private OrderDto convertToDto(Order order) {
        OrderDto orderDto = new OrderDto();
        orderDto.setId(order.getId());
        orderDto.setUserId(order.getUser().getId());
        orderDto.setOrderDate(order.getOrderDate());
        orderDto.setOrderItems(order.getOrderItems().stream()
                .map(this::convertToOrderItemDto)
                .collect(Collectors.toList()));
        return orderDto;
    }

    private OrderItemDto convertToOrderItemDto(OrderItem orderItem) {
        OrderItemDto orderItemDto = new OrderItemDto();
        orderItemDto.setId(orderItem.getId());
        orderItemDto.setOrderId(orderItem.getOrder().getId());
        orderItemDto.setProductId(orderItem.getProduct().getId());
        orderItemDto.setQuantity(orderItem.getQuantity());
        orderItemDto.setPrice(orderItem.getPrice());
        return orderItemDto;
    }
}
