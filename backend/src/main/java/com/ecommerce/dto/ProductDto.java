package com.ecommerce.dto;

import com.ecommerce.entity.Order;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ProductDto {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Response {
        private Long id;
        private String name;
        private String description;
        private BigDecimal price;
        private BigDecimal originalPrice;
        private double discountPercentage;
        private Integer stock;
        private String brand;
        private String sku;
        private Long categoryId;
        private String categoryName;
        private List<String> images;
        private Double averageRating;
        private Integer totalReviews;
        private boolean featured;
        private boolean active;
        private String tags;
        private LocalDateTime createdAt;
    }

    @Data
    public static class Request {
        @NotBlank private String name;
        private String description;
        @NotNull @DecimalMin("0.01") private BigDecimal price;
        private BigDecimal originalPrice;
        @NotNull @Min(0) private Integer stock;
        private String brand;
        private String sku;
        @NotNull private Long categoryId;
        private List<String> images;
        private boolean featured;
        private String tags;
    }
}
