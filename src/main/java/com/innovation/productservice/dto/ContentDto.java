package com.innovation.productservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentDto {

    @JsonProperty("contentId")
    private String contentId;

    @JsonProperty("contentType")
    private String contentType;

    @JsonProperty("contentUrl")
    private String contentUrl;

    @JsonProperty("description")
    private String description;

    @JsonProperty("order")
    private Integer order;
}

