package com.ecommerce.dto;

import com.ecommerce.entity.Order;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDto {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Response {
        private Long id;
        private String orderNumber;
        private List<OrderItemDto> items;
        private AddressDto shippingAddress;
        private BigDecimal subtotal;
        private BigDecimal shippingFee;
        private BigDecimal tax;
        private BigDecimal discount;
        private BigDecimal total;
        private Order.OrderStatus status;
        private Order.PaymentStatus paymentStatus;
        private String razorpayOrderId;
        private LocalDateTime createdAt;
        private LocalDateTime deliveredAt;
        private String trackingNumber;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class OrderItemDto {
        private Long id;
        private Long productId;
        private String productName;
        private String productImage;
        private Integer quantity;
        private BigDecimal price;
        private BigDecimal subtotal;
    }

    @Data
    public static class CreateRequest {
        private Long shippingAddressId;
        private String couponCode;
        private String notes;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AddressDto {
        private Long id;
        private String fullName;
        private String phone;
        private String addressLine1;
        private String addressLine2;
        private String city;
        private String state;
        private String pincode;
        private String country;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PaymentVerifyRequest {
        private String razorpayOrderId;
        private String razorpayPaymentId;
        private String razorpaySignature;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class RazorpayOrderResponse {
        private String razorpayOrderId;
        private BigDecimal amount;
        private String currency;
        private String orderNumber;
        private Long orderId;
    }
}
