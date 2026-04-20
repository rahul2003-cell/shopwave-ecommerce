package com.ecommerce.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

public class CartDto {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Response {
        private Long id;
        private List<CartItemDto> items;
        private BigDecimal totalPrice;
        private int totalItems;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class CartItemDto {
        private Long id;
        private Long productId;
        private String productName;
        private String productImage;
        private BigDecimal productPrice;
        private Integer quantity;
        private BigDecimal subtotal;
        private Integer availableStock;
    }

    @Data
    public static class AddItemRequest {
        private Long productId;
        private Integer quantity;
        private String size;
        private String color;
    }

    @Data
    public static class UpdateItemRequest {
        private Integer quantity;
    }
}
