package com.innovation.productservice.service;

import com.innovation.productservice.dto.ProductCreationRequest;
import com.innovation.productservice.dto.ProductResponse;

public interface ProductService {

    ProductResponse createProduct(ProductCreationRequest request);

    ProductResponse getProductByProductId(String productId);
}

