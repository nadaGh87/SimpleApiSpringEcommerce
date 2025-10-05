package com.gestion.projectspringboot.repository;

import com.gestion.projectspringboot.entity.Order;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepo extends JpaRepository<Order, Long> {
}