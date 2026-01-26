package com.innovation.productservice.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standard error response structure for all API errors
 * Provides consistent error format across the application
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    /**
     * Timestamp when the error occurred
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    /**
     * HTTP status code (e.g., 400, 404, 500)
     */
    private int status;

    /**
     * Error category or type (e.g., "Validation Failed", "Product Not Found")
     */
    private String error;

    /**
     * Human-readable error message describing what went wrong
     */
    private String message;

    /**
     * Request path that caused the error (optional)
     */
    private String path;

    /**
     * Application-specific error code for tracking (optional)
     */
    private String errorCode;

    /**
     * Map of field-level validation errors (only for validation failures)
     * Key: field name, Value: validation error message
     */
    private Map<String, String> validationErrors;

    /**
     * Additional error details or metadata (optional)
     */
    private Map<String, Object> details;
}
