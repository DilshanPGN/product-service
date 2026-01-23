package com.innovation.productservice.repository;

import com.innovation.productservice.entity.Product;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends CrudRepository<Product, Long> {

    Optional<Product> findByProductId(String productId);

    boolean existsByProductId(String productId);
}

