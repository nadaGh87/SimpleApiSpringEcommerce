package com.gestion.projectspringboot.repository;
import com.gestion.projectspringboot.entity.Category;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepo extends JpaRepository<Category, Long> {
}