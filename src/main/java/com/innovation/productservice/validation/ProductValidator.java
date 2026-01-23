package com.innovation.productservice.validation;

import com.innovation.productservice.dto.ContentDto;
import com.innovation.productservice.dto.ProductCreationRequest;
import com.innovation.productservice.exception.ValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class ProductValidator {

    private static final int MAX_PRODUCT_ID_LENGTH = 255;
    private static final int MAX_MATERIAL_NUMBER_LENGTH = 255;
    private static final int MIN_DESCRIPTION_LENGTH = 10;
    private static final int MAX_DESCRIPTION_LENGTH = 5000;
    private static final int MAX_CONTENTS_SIZE = 100;
    private static final int MAX_METADATA_SIZE = 50;
    private static final String PRODUCT_ID_PATTERN = "^[A-Z0-9-]+$";
    private static final String PRIORITY_PATTERN = "^(LOW|MEDIUM|HIGH|CRITICAL)$";

    public void validateProductCreationRequest(ProductCreationRequest request) {
        log.debug("Validating product creation request for productId: {}", request.getProductId());

        List<String> errors = new ArrayList<>();

        validateProductId(request.getProductId(), errors);
        validateMaterialNumber(request.getMaterialNumber(), errors);
        validateDescription(request.getDescription(), errors);
        validateProductType(request.getProductType(), errors);
        validateDates(request, errors);
        validatePriority(request.getPriority(), errors);
        validateContents(request.getContents(), errors);
        validateMetadata(request.getMetadata(), errors);

        if (!errors.isEmpty()) {
            log.error("Validation failed for product {}: {}", request.getProductId(), errors);
            throw new ValidationException("Product validation failed", errors);
        }

        log.debug("Product validation passed for productId: {}", request.getProductId());
    }

    private void validateProductId(String productId, List<String> errors) {
        if (productId == null || productId.trim().isEmpty()) {
            errors.add("Product ID cannot be null or empty");
            return;
        }

        if (productId.length() > MAX_PRODUCT_ID_LENGTH) {
            errors.add("Product ID cannot exceed " + MAX_PRODUCT_ID_LENGTH + " characters");
        }

        if (!productId.matches(PRODUCT_ID_PATTERN)) {
            errors.add("Product ID must contain only uppercase letters, numbers, and hyphens");
        }
    }

    private void validateMaterialNumber(String materialNumber, List<String> errors) {
        if (materialNumber != null && materialNumber.length() > MAX_MATERIAL_NUMBER_LENGTH) {
            errors.add("Material number cannot exceed " + MAX_MATERIAL_NUMBER_LENGTH + " characters");
        }
    }

    private void validateDescription(String description, List<String> errors) {
        if (description == null || description.trim().isEmpty()) {
            errors.add("Description cannot be null or empty");
            return;
        }

        if (description.length() < MIN_DESCRIPTION_LENGTH) {
            errors.add("Description must be at least " + MIN_DESCRIPTION_LENGTH + " characters long");
        }

        if (description.length() > MAX_DESCRIPTION_LENGTH) {
            errors.add("Description cannot exceed " + MAX_DESCRIPTION_LENGTH + " characters");
        }
    }

    private void validateProductType(Object productType, List<String> errors) {
        if (productType == null) {
            errors.add("Product type cannot be null");
        }
    }

    private void validateDates(ProductCreationRequest request, List<String> errors) {
        if (request.getStartDate() != null && request.getEndDate() != null
                && request.getEndDate().isBefore(request.getStartDate())) {
            errors.add("End date cannot be before start date");
        }
    }

    private void validatePriority(String priority, List<String> errors) {
        if (priority != null && !priority.matches(PRIORITY_PATTERN)) {
            errors.add("Priority must be one of: LOW, MEDIUM, HIGH, CRITICAL");
        }
    }

    private void validateContents(List<ContentDto> contents, List<String> errors) {
        if (contents == null || contents.isEmpty()) {
            return;
        }

        if (contents.size() > MAX_CONTENTS_SIZE) {
            errors.add("Contents list cannot exceed " + MAX_CONTENTS_SIZE + " items");
        }

        for (int i = 0; i < contents.size(); i++) {
            validateContentItem(contents.get(i), i, errors);
        }
    }

    private void validateContentItem(ContentDto content, int index, List<String> errors) {
        if (content.getContentId() == null || content.getContentId().trim().isEmpty()) {
            errors.add("Content item at index " + index + " must have a contentId");
        }

        if (content.getContentType() == null || content.getContentType().trim().isEmpty()) {
            errors.add("Content item at index " + index + " must have a contentType");
        }
    }

    private void validateMetadata(java.util.Map<String, Object> metadata, List<String> errors) {
        if (metadata != null && metadata.size() > MAX_METADATA_SIZE) {
            errors.add("Metadata map cannot exceed " + MAX_METADATA_SIZE + " key-value pairs");
        }
    }
}
