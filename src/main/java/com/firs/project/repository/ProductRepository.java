package com.firs.project.repository;

import com.firs.project.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findAllByNameIn(java.util.Collection<String> names);
}