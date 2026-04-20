package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.dto.AuthDto;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.User;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.AuthService;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final AuthService authService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardStats>> getDashboard() {
        long totalUsers = userRepository.count();
        long totalProducts = productRepository.count();
        long totalOrders = orderRepository.count();
        BigDecimal totalRevenue = orderRepository.getTotalRevenue();
        long pendingOrders = orderRepository.countByStatus(Order.OrderStatus.PENDING);
        long deliveredOrders = orderRepository.countByStatus(Order.OrderStatus.DELIVERED);

        DashboardStats stats = DashboardStats.builder()
                .totalUsers(totalUsers)
                .totalProducts(totalProducts)
                .totalOrders(totalOrders)
                .totalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                .pendingOrders(pendingOrders)
                .deliveredOrders(deliveredOrders)
                .recentOrders(orderRepository.findTop5ByOrderByCreatedAtDesc()
                        .stream().map(o -> RecentOrder.builder()
                                .id(o.getId())
                                .orderNumber(o.getOrderNumber())
                                .customerName(o.getUser().getName())
                                .total(o.getTotal())
                                .status(o.getStatus().name())
                                .build()).toList())
                .build();

        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<AuthDto.UserDto>>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<AuthDto.UserDto> users = userRepository
                .findAll(PageRequest.of(page, size, Sort.by("createdAt").descending()))
                .map(authService::mapToUserDto);
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @PatchMapping("/users/{id}/role")
    public ResponseEntity<ApiResponse<Void>> updateUserRole(@PathVariable Long id, @RequestParam String role) {
        User user = userRepository.findById(id).orElseThrow();
        user.setRole(User.Role.valueOf(role));
        userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.success("Role updated", null));
    }

    @Data @Builder
    public static class DashboardStats {
        private long totalUsers;
        private long totalProducts;
        private long totalOrders;
        private BigDecimal totalRevenue;
        private long pendingOrders;
        private long deliveredOrders;
        private List<RecentOrder> recentOrders;
    }

    @Data @Builder
    public static class RecentOrder {
        private Long id;
        private String orderNumber;
        private String customerName;
        private BigDecimal total;
        private String status;
    }
}
