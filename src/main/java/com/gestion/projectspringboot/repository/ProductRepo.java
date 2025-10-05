package com.gestion.projectspringboot.repository;

import com.gestion.projectspringboot.entity.Product;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepo extends JpaRepository<Product, Long> {
}