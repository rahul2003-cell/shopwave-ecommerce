package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.entity.*;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<List<Review>>> getProductReviews(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.success(
                reviewRepository.findByProductIdOrderByCreatedAtDesc(productId)));
    }

    @PostMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<Review>> addReview(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long productId,
            @RequestBody Review request) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (reviewRepository.existsByUserIdAndProductId(user.getId(), productId)) {
            throw new BadRequestException("You have already reviewed this product");
        }
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", productId));

        Review review = Review.builder()
                .user(user).product(product)
                .rating(request.getRating()).title(request.getTitle())
                .comment(request.getComment()).build();
        Review saved = reviewRepository.save(review);

        // Update product rating
        Double avgRating = reviewRepository.getAverageRating(productId);
        Long count = reviewRepository.countByProductId(productId);
        product.setAverageRating(avgRating);
        product.setTotalReviews(count.intValue());
        productRepository.save(product);

        return ResponseEntity.ok(ApiResponse.success("Review added", saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteReview(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review", id));
        if (!review.getUser().getEmail().equals(userDetails.getUsername())) {
            throw new BadRequestException("Not authorized");
        }
        reviewRepository.delete(review);
        return ResponseEntity.ok(ApiResponse.success("Review deleted", null));
    }
}
