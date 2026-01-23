package com.innovation.productservice.exception;

import lombok.Getter;

import java.util.List;

@Getter
public class ValidationException extends RuntimeException {

    private final List<String> errors;

    public ValidationException(String message, List<String> errors) {
        super(message);
        this.errors = errors;
    }
}
package com.innovation.productservice.validation;

import com.innovation.productservice.dto.ProductCreationRequest;
import com.innovation.productservice.exception.ValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class ProductValidator {

    public void validateProductCreationRequest(ProductCreationRequest request) {
        log.debug("Validating product creation request for productId: {}", request.getProductId());

        List<String> errors = new ArrayList<>();

        // Validate productId
        if (request.getProductId() == null || request.getProductId().trim().isEmpty()) {
            errors.add("Product ID cannot be null or empty");
        } else if (request.getProductId().length() > 255) {
            errors.add("Product ID cannot exceed 255 characters");
        } else if (!request.getProductId().matches("^[A-Z0-9-]+$")) {
            errors.add("Product ID must contain only uppercase letters, numbers, and hyphens");
        }

        // Validate materialNumber if present
        if (request.getMaterialNumber() != null && request.getMaterialNumber().length() > 255) {
            errors.add("Material number cannot exceed 255 characters");
        }

        // Validate description
        if (request.getDescription() == null || request.getDescription().trim().isEmpty()) {
            errors.add("Description cannot be null or empty");
        } else if (request.getDescription().length() < 10) {
            errors.add("Description must be at least 10 characters long");
        } else if (request.getDescription().length() > 5000) {
            errors.add("Description cannot exceed 5000 characters");
        }

        // Validate productType
        if (request.getProductType() == null) {
            errors.add("Product type cannot be null");
        }

        // Validate dates
        if (request.getStartDate() != null && request.getEndDate() != null) {
            if (request.getEndDate().isBefore(request.getStartDate())) {
                errors.add("End date cannot be before start date");
            }
        }

        // Validate start date is not in the past (optional, uncomment if needed)
        // if (request.getStartDate() != null && request.getStartDate().isBefore(LocalDate.now())) {
        //     errors.add("Start date cannot be in the past");
        // }

        // Validate priority if present
        if (request.getPriority() != null) {
            if (!request.getPriority().matches("^(LOW|MEDIUM|HIGH|CRITICAL)$")) {
                errors.add("Priority must be one of: LOW, MEDIUM, HIGH, CRITICAL");
            }
        }

        // Validate contents if present
        if (request.getContents() != null && !request.getContents().isEmpty()) {
            if (request.getContents().size() > 100) {
                errors.add("Contents list cannot exceed 100 items");
            }

            // Validate each content item
            for (int i = 0; i < request.getContents().size(); i++) {
                var content = request.getContents().get(i);
                if (content.getContentId() == null || content.getContentId().trim().isEmpty()) {
                    errors.add("Content item at index " + i + " must have a contentId");
                }
                if (content.getContentType() == null || content.getContentType().trim().isEmpty()) {
                    errors.add("Content item at index " + i + " must have a contentType");
                }
            }
        }

        // Validate metadata if present
        if (request.getMetadata() != null && request.getMetadata().size() > 50) {
            errors.add("Metadata map cannot exceed 50 key-value pairs");
        }

        // If there are validation errors, throw exception
        if (!errors.isEmpty()) {
            log.error("Validation failed for product {}: {}", request.getProductId(), errors);
            throw new ValidationException("Product validation failed", errors);
        }

        log.debug("Product validation passed for productId: {}", request.getProductId());
    }
}

