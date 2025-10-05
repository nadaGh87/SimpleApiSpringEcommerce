package com.gestion.projectspringboot.service;

import com.gestion.projectspringboot.dto.OrderItemDto;
import com.gestion.projectspringboot.entity.OrderItem;
import com.gestion.projectspringboot.entity.Order;
import com.gestion.projectspringboot.entity.Product;
import com.gestion.projectspringboot.repository.OrderRepo;
import com.gestion.projectspringboot.repository.OrderItemRepo;
import com.gestion.projectspringboot.repository.ProductRepo;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderItemService {
    private final OrderItemRepo orderItemRepo;
    private final OrderRepo orderRepo;
    private final ProductRepo productRepo;

    public OrderItemService(OrderItemRepo orderItemRepo, OrderRepo orderRepo, ProductRepo productRepo) {
        this.orderItemRepo = orderItemRepo;
        this.orderRepo = orderRepo;
        this.productRepo = productRepo;
    }

    public OrderItemDto createOrderItem(OrderItemDto orderItemDto) {
        Optional<Order> order = orderRepo.findById(orderItemDto.getOrderId());
        Optional<Product> product = productRepo.findById(orderItemDto.getProductId());
        if (order.isPresent() && product.isPresent()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order.get());
            orderItem.setProduct(product.get());
            orderItem.setQuantity(orderItemDto.getQuantity());
            orderItem.setPrice(orderItemDto.getPrice());
            orderItem = orderItemRepo.save(orderItem);
            return convertToDto(orderItem);
        }
        return null;
    }

    public List<OrderItemDto> getAllOrderItems() {
        return orderItemRepo.findAll().stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public OrderItemDto getOrderItemById(Long id) {
        return orderItemRepo.findById(id).map(this::convertToDto).orElse(null);
    }

    public OrderItemDto updateOrderItem(Long id, OrderItemDto orderItemDto) {
        Optional<OrderItem> optionalOrderItem = orderItemRepo.findById(id);
        if (optionalOrderItem.isPresent()) {
            OrderItem orderItem = optionalOrderItem.get();
            Optional<Order> order = orderRepo.findById(orderItemDto.getOrderId());
            Optional<Product> product = productRepo.findById(orderItemDto.getProductId());
            if (order.isPresent() && product.isPresent()) {
                orderItem.setOrder(order.get());
                orderItem.setProduct(product.get());
                orderItem.setQuantity(orderItemDto.getQuantity());
                orderItem.setPrice(orderItemDto.getPrice());
                orderItem = orderItemRepo.save(orderItem);
                return convertToDto(orderItem);
            }
        }
        return null;
    }

    public boolean deleteOrderItem(Long id) {
        if (orderItemRepo.existsById(id)) {
            orderItemRepo.deleteById(id);
            return true;
        }
        return false;
    }

    private OrderItemDto convertToDto(OrderItem orderItem) {
        OrderItemDto orderItemDto = new OrderItemDto();
        orderItemDto.setId(orderItem.getId());
        orderItemDto.setOrderId(orderItem.getOrder().getId());
        orderItemDto.setProductId(orderItem.getProduct().getId());
        orderItemDto.setQuantity(orderItem.getQuantity());
        orderItemDto.setPrice(orderItem.getPrice());
        return orderItemDto;
    }
}
