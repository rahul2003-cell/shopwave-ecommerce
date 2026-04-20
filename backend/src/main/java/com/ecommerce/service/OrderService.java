package com.ecommerce.service;

import com.ecommerce.dto.OrderDto;
import com.ecommerce.entity.*;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.*;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final ProductRepository productRepository;

    @Value("${app.razorpay.key-id}")
    private String razorpayKeyId;

    @Value("${app.razorpay.key-secret}")
    private String razorpayKeySecret;

    @Transactional
    public OrderDto.RazorpayOrderResponse createOrder(String email, OrderDto.CreateRequest request) {
        User user = getUser(email);
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BadRequestException("Cart is empty"));

        if (cart.getItems().isEmpty()) throw new BadRequestException("Cart is empty");

        Address address = addressRepository.findById(request.getShippingAddressId())
                .orElseThrow(() -> new ResourceNotFoundException("Address", request.getShippingAddressId()));

        // Validate stock & calculate totals
        BigDecimal subtotal = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            if (product.getStock() < cartItem.getQuantity()) {
                throw new BadRequestException("Insufficient stock for: " + product.getName());
            }
            subtotal = subtotal.add(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));

            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .productName(product.getName())
                    .productImage(!product.getImages().isEmpty() ? product.getImages().get(0) : null)
                    .quantity(cartItem.getQuantity())
                    .price(product.getPrice())
                    .build();
            orderItems.add(orderItem);
        }

        BigDecimal shipping = subtotal.compareTo(new BigDecimal("499")) >= 0 ? BigDecimal.ZERO : new BigDecimal("49");
        BigDecimal tax = subtotal.multiply(new BigDecimal("0.18")).setScale(2, java.math.RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(shipping).add(tax);

        // Create Razorpay order
        String razorpayOrderId = createRazorpayOrder(total);

        // Persist order
        Order order = Order.builder()
                .orderNumber("SW" + System.currentTimeMillis())
                .user(user)
                .shippingAddress(address)
                .subtotal(subtotal)
                .shippingFee(shipping)
                .tax(tax)
                .total(total)
                .razorpayOrderId(razorpayOrderId)
                .notes(request.getNotes())
                .build();

        Order savedOrder = orderRepository.save(order);
        orderItems.forEach(item -> item.setOrder(savedOrder));
        savedOrder.setItems(orderItems);
        orderRepository.save(savedOrder);

        return OrderDto.RazorpayOrderResponse.builder()
                .razorpayOrderId(razorpayOrderId)
                .amount(total)
                .currency("INR")
                .orderNumber(savedOrder.getOrderNumber())
                .orderId(savedOrder.getId())
                .build();
    }

    @Transactional
    public OrderDto.Response verifyPayment(String email, OrderDto.PaymentVerifyRequest request) {
        Order order = orderRepository.findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        // Verify signature
        if (!verifyRazorpaySignature(request)) {
            order.setPaymentStatus(Order.PaymentStatus.FAILED);
            orderRepository.save(order);
            throw new BadRequestException("Payment verification failed");
        }

        // Update order
        order.setRazorpayPaymentId(request.getRazorpayPaymentId());
        order.setRazorpaySignature(request.getRazorpaySignature());
        order.setPaymentStatus(Order.PaymentStatus.PAID);
        order.setStatus(Order.OrderStatus.CONFIRMED);

        // Reduce stock
        order.getItems().forEach(item -> {
            Product product = item.getProduct();
            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);
        });

        // Clear cart
        cartRepository.findByUserId(order.getUser().getId()).ifPresent(cart -> {
            cart.getItems().clear();
            cartRepository.save(cart);
        });

        return mapToResponse(orderRepository.save(order));
    }

    public Page<OrderDto.Response> getUserOrders(String email, int page, int size) {
        User user = getUser(email);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable).map(this::mapToResponse);
    }

    public OrderDto.Response getOrderById(String email, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        if (!order.getUser().getEmail().equals(email)) throw new BadRequestException("Access denied");
        return mapToResponse(order);
    }

    // Admin methods
    public Page<OrderDto.Response> getAllOrders(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return orderRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Transactional
    public OrderDto.Response updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        order.setStatus(Order.OrderStatus.valueOf(status));
        if (status.equals("DELIVERED")) order.setDeliveredAt(LocalDateTime.now());
        return mapToResponse(orderRepository.save(order));
    }

    private String createRazorpayOrder(BigDecimal amount) {
        try {
            RazorpayClient client = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
            JSONObject options = new JSONObject();
            options.put("amount", amount.multiply(new BigDecimal("100")).intValue()); // paise
            options.put("currency", "INR");
            options.put("receipt", "SW" + System.currentTimeMillis());
            com.razorpay.Order razorpayOrder = client.orders.create(options);
            return razorpayOrder.get("id");
        } catch (RazorpayException e) {
            log.error("Razorpay error: ", e);
            // In dev mode, return mock order id
            return "order_mock_" + System.currentTimeMillis();
        }
    }

    private boolean verifyRazorpaySignature(OrderDto.PaymentVerifyRequest request) {
        try {
            String payload = request.getRazorpayOrderId() + "|" + request.getRazorpayPaymentId();
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(razorpayKeySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) hexString.append(String.format("%02x", b));
            return hexString.toString().equals(request.getRazorpaySignature());
        } catch (Exception e) {
            log.error("Signature verification error: ", e);
            return false;
        }
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private OrderDto.Response mapToResponse(Order order) {
        List<OrderDto.OrderItemDto> items = order.getItems().stream().map(item ->
                OrderDto.OrderItemDto.builder()
                        .id(item.getId())
                        .productId(item.getProduct() != null ? item.getProduct().getId() : null)
                        .productName(item.getProductName())
                        .productImage(item.getProductImage())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .subtotal(item.getSubtotal())
                        .build()
        ).toList();

        OrderDto.AddressDto addressDto = null;
        if (order.getShippingAddress() != null) {
            Address a = order.getShippingAddress();
            addressDto = OrderDto.AddressDto.builder()
                    .id(a.getId()).fullName(a.getFullName()).phone(a.getPhone())
                    .addressLine1(a.getAddressLine1()).addressLine2(a.getAddressLine2())
                    .city(a.getCity()).state(a.getState()).pincode(a.getPincode()).country(a.getCountry())
                    .build();
        }

        return OrderDto.Response.builder()
                .id(order.getId()).orderNumber(order.getOrderNumber())
                .items(items).shippingAddress(addressDto)
                .subtotal(order.getSubtotal()).shippingFee(order.getShippingFee())
                .tax(order.getTax()).discount(order.getDiscount()).total(order.getTotal())
                .status(order.getStatus()).paymentStatus(order.getPaymentStatus())
                .razorpayOrderId(order.getRazorpayOrderId())
                .createdAt(order.getCreatedAt()).deliveredAt(order.getDeliveredAt())
                .trackingNumber(order.getTrackingNumber())
                .build();
    }
}
