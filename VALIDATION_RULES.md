# Product Validation Rules

This document describes the validation rules applied to product creation requests.

## Validation Class
`ProductValidator.java` - Located in `com.innovation.productservice.validation` package

## Validation Rules

### 1. Product ID Validations
- ✅ **Required**: Cannot be null or empty
- ✅ **Max Length**: Cannot exceed 255 characters
- ✅ **Format**: Must contain only uppercase letters, numbers, and hyphens (A-Z, 0-9, -)
- ✅ **Pattern**: `^[A-Z0-9-]+$`

**Valid Examples:**
- `PROD-001`
- `PRODUCT-2024-001`
- `ITEM-XYZ-123`

**Invalid Examples:**
- `prod-001` (lowercase)
- `PROD_001` (underscore not allowed)
- `PROD 001` (space not allowed)
- `prod@001` (special characters not allowed)

### 2. Material Number Validations
- ✅ **Optional**: Can be null
- ✅ **Max Length**: Cannot exceed 255 characters (if provided)

### 3. Description Validations
- ✅ **Required**: Cannot be null or empty
- ✅ **Min Length**: Must be at least 10 characters
- ✅ **Max Length**: Cannot exceed 5000 characters

### 4. Product Type Validations
- ✅ **Required**: Cannot be null
- ✅ **Valid Values**: Must be one of:
  - `PHYSICAL`
  - `DIGITAL`
  - `SUBSCRIPTION`

### 5. Date Validations
- ✅ **End Date**: Cannot be before start date (if both are provided)
- ✅ **Optional**: Both dates are optional

### 6. Priority Validations
- ✅ **Optional**: Can be null
- ✅ **Valid Values** (if provided): Must be one of:
  - `LOW`
  - `MEDIUM`
  - `HIGH`
  - `CRITICAL`

### 7. Contents Validations
- ✅ **Optional**: Can be null or empty
- ✅ **Max Items**: Cannot exceed 100 items
- ✅ **Content ID**: Each content item must have a non-empty contentId
- ✅ **Content Type**: Each content item must have a non-empty contentType

### 8. Metadata Validations
- ✅ **Optional**: Can be null or empty
- ✅ **Max Entries**: Cannot exceed 50 key-value pairs

## Error Response Format

When validation fails, you'll receive a **400 Bad Request** response:

```json
{
  "timestamp": "2026-01-23 11:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Product validation failed",
  "validationErrors": {
    "error1": "Product ID must contain only uppercase letters, numbers, and hyphens",
    "error2": "Description must be at least 10 characters long",
    "error3": "Priority must be one of: LOW, MEDIUM, HIGH, CRITICAL"
  }
}
```

## Usage in Service Layer

The validation is automatically called in `ProductServiceImpl.createProduct()` before:
1. Checking if product already exists
2. Saving to the database

```java
@Override
@Transactional
public ProductResponse createProduct(ProductCreationRequest request) {
    // Step 1: Validate request
    productValidator.validateProductCreationRequest(request);
    
    // Step 2: Check duplicates
    if (productRepository.existsByProductId(request.getProductId())) {
        throw new ProductAlreadyExistsException(...);
    }
    
    // Step 3: Save product
    // ...
}
```

## Test Cases

### Valid Request Example:
```json
{
  "productId": "PROD-001",
  "materialNumber": "MAT-12345",
  "description": "High-performance laptop with excellent features",
  "productType": "PHYSICAL",
  "startDate": "2024-01-01",
  "endDate": "2024-12-31",
  "priority": "HIGH",
  "processed": false
}
```

### Invalid Request Examples:

#### 1. Invalid Product ID Format:
```json
{
  "productId": "prod_001",  // Lowercase and underscore
  "description": "Test product",
  "productType": "PHYSICAL"
}
```
**Error**: "Product ID must contain only uppercase letters, numbers, and hyphens"

#### 2. Description Too Short:
```json
{
  "productId": "PROD-001",
  "description": "Short",  // Less than 10 characters
  "productType": "PHYSICAL"
}
```
**Error**: "Description must be at least 10 characters long"

#### 3. Invalid Priority:
```json
{
  "productId": "PROD-001",
  "description": "Test product description",
  "productType": "PHYSICAL",
  "priority": "SUPER_HIGH"  // Invalid value
}
```
**Error**: "Priority must be one of: LOW, MEDIUM, HIGH, CRITICAL"

#### 4. End Date Before Start Date:
```json
{
  "productId": "PROD-001",
  "description": "Test product description",
  "productType": "PHYSICAL",
  "startDate": "2024-12-31",
  "endDate": "2024-01-01"  // Before start date
}
```
**Error**: "End date cannot be before start date"

## Customization

To add or modify validation rules, edit:
```
src/main/java/com/innovation/productservice/validation/ProductValidator.java
```

To enable past date validation for startDate, uncomment lines 57-59 in ProductValidator.java.

