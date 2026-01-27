package com.innovation.productservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.innovation.productservice.enums.Priority;
import com.innovation.productservice.enums.ProductType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductCreationRequest {

    @JsonProperty("productId")
    @NotBlank(message = "Product ID is required")
    private String productId;

    @JsonProperty("materialNumber")
    private String materialNumber;

    @JsonProperty("description")
    @NotBlank(message = "Description is required")
    private String description;

    @JsonProperty("productType")
    @NotNull(message = "Product type is required")
    private ProductType productType;

    @JsonProperty("startDate")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonProperty("endDate")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    @JsonProperty("contents")
    private List<ContentDto> contents;

    @JsonProperty("metadata")
    private Map<String, Object> metadata;

    @JsonProperty("priority")
    private Priority priority;

    @JsonProperty("processed")
    private boolean processed;
}
