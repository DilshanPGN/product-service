package com.innovation.productservice.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.innovation.productservice.dto.ContentDto;
import com.innovation.productservice.dto.ProductCreationRequest;
import com.innovation.productservice.dto.ProductResponse;
import com.innovation.productservice.entity.Product;
import com.innovation.productservice.enums.Priority;
import com.innovation.productservice.exception.DataProcessingException;
import com.innovation.productservice.exception.InvalidPriorityException;
import com.innovation.productservice.exception.ProductAlreadyExistsException;
import com.innovation.productservice.exception.ProductNotFoundException;
import com.innovation.productservice.repository.ProductRepository;
import com.innovation.productservice.service.ProductService;
import com.innovation.productservice.validation.ProductValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;
    private final ProductValidator productValidator;

    @Override
    @Transactional
    public ProductResponse createProduct(ProductCreationRequest request) {
        log.info("Creating product with productId: {}", request.getProductId());

        // Validate product creation request
        productValidator.validateProductCreationRequest(request);

        // Check if product already exists
        if (productRepository.existsByProductId(request.getProductId())) {
            log.error("Product with productId {} already exists", request.getProductId());
            throw new ProductAlreadyExistsException(
                    String.format("Product with ID '%s' already exists in the system. Please use a different product ID or update the existing product.",
                            request.getProductId())
            );
        }

        // Convert DTO to Entity
        Product product = mapToEntity(request);

        // Save to database
        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with productId: {}", savedProduct.getProductId());

        // Convert Entity to Response DTO
        return mapToResponse(savedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductByProductId(String productId) {
        log.info("Fetching product with productId: {}", productId);

        Product product = productRepository.findByProductId(productId)
                .orElseThrow(() -> {
                    log.error("Product not found with productId: {}", productId);
                    return new ProductNotFoundException(
                            String.format("Product with ID '%s' not found. Please verify the product ID and try again.",
                                    productId)
                    );
                });

        log.info("Product found with productId: {}", product.getProductId());
        return mapToResponse(product);
    }

    private Product mapToEntity(ProductCreationRequest request) {
        Product product = Product.builder()
                .productId(request.getProductId())
                .materialNumber(request.getMaterialNumber())
                .description(request.getDescription())
                .productType(request.getProductType())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .priority(request.getPriority() != null ? request.getPriority().name() : null)
                .processed(request.isProcessed())
                .build();

        // Convert contents list to JSON string
        if (request.getContents() != null && !request.getContents().isEmpty()) {
            try {
                product.setContents(objectMapper.writeValueAsString(request.getContents()));
            } catch (JsonProcessingException e) {
                log.error("Error converting contents to JSON for product {}: {}", request.getProductId(), e.getMessage());
                throw new DataProcessingException(
                        "Failed to process product contents data. Please ensure the contents are in valid format.", e);
            }
        }

        // Convert metadata map to JSON string
        if (request.getMetadata() != null && !request.getMetadata().isEmpty()) {
            try {
                product.setMetadata(objectMapper.writeValueAsString(request.getMetadata()));
            } catch (JsonProcessingException e) {
                log.error("Error converting metadata to JSON for product {}: {}", request.getProductId(), e.getMessage());
                throw new DataProcessingException(
                        "Failed to process product metadata. Please ensure the metadata is in valid format.", e);
            }
        }

        return product;
    }

    private ProductResponse mapToResponse(Product product) {
        // Validate and convert priority from String to enum
        Priority priorityEnum = null;
        if (product.getPriority() != null && !product.getPriority().trim().isEmpty()) {
            try {
                priorityEnum = Priority.valueOf(product.getPriority().toUpperCase());
                log.debug("Successfully converted priority '{}' to enum for product: {}",
                         product.getPriority(), product.getProductId());
            } catch (IllegalArgumentException e) {
                String errorMessage = String.format(
                    "Invalid priority value '%s' found in database for product ID '%s'. Allowed values are: LOW, MEDIUM, HIGH, CRITICAL",
                    product.getPriority(), product.getProductId()
                );
                log.error("Database contains invalid priority value. Product ID: {}, Priority: {}",
                         product.getProductId(), product.getPriority());
                throw new InvalidPriorityException(errorMessage, e);
            }
        }

        ProductResponse response = ProductResponse.builder()
                .productId(product.getProductId())
                .materialNumber(product.getMaterialNumber())
                .description(product.getDescription())
                .productType(product.getProductType())
                .startDate(product.getStartDate())
                .endDate(product.getEndDate())
                .priority(priorityEnum)
                .processed(product.isProcessed())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();

        // Convert JSON string to contents list
        if (product.getContents() != null && !product.getContents().isEmpty()) {
            try {
                List<ContentDto> contents = objectMapper.readValue(
                        product.getContents(),
                        new TypeReference<>() {}
                );
                response.setContents(contents);
            } catch (JsonProcessingException e) {
                log.error("Error parsing contents JSON for product {}: {}", product.getProductId(), e.getMessage());
                // Set empty list instead of throwing exception for read operations
                response.setContents(List.of());
            }
        }

        // Convert JSON string to metadata map
        if (product.getMetadata() != null && !product.getMetadata().isEmpty()) {
            try {
                Map<String, Object> metadata = objectMapper.readValue(
                        product.getMetadata(),
                        new TypeReference<>() {}
                );
                response.setMetadata(metadata);
            } catch (JsonProcessingException e) {
                log.error("Error parsing metadata JSON for product {}: {}", product.getProductId(), e.getMessage());
                // Set empty map instead of throwing exception for read operations
                response.setMetadata(Map.of());
            }
        }

        return response;
    }
}
