package com.innovation.productservice.controller;

import com.innovation.productservice.dto.ProductCreationRequest;
import com.innovation.productservice.dto.ProductResponse;
import com.innovation.productservice.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody ProductCreationRequest request) {
        log.info("Received request to create product: {}", request.getProductId());
        ProductResponse response = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable String productId) {
        log.info("Received request to get product: {}", productId);
        ProductResponse response = productService.getProductByProductId(productId);
        return ResponseEntity.ok(response);
    }
}

