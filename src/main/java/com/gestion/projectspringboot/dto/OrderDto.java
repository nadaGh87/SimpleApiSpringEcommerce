package com.gestion.projectspringboot.dto;


import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderDto{
    private Long id;
    private Long userId;
    private LocalDateTime orderDate;
    private List<OrderItemDto> orderItems;
}