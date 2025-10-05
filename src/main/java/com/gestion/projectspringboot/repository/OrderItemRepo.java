package com.gestion.projectspringboot.repository;

import com.gestion.projectspringboot.entity.OrderItem;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepo extends JpaRepository<OrderItem, Long> {
}