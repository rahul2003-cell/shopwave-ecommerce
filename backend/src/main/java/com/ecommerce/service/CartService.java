package com.ecommerce.service;

import com.ecommerce.dto.CartDto;
import com.ecommerce.entity.*;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CartDto.Response getCart(String email) {
        User user = getUser(email);
        Cart cart = getOrCreateCart(user);
        return mapToResponse(cart);
    }

    @Transactional
    public CartDto.Response addItem(String email, CartDto.AddItemRequest request) {
        User user = getUser(email);
        Cart cart = getOrCreateCart(user);
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", request.getProductId()));

        if (product.getStock() < request.getQuantity()) {
            throw new BadRequestException("Insufficient stock. Available: " + product.getStock());
        }

        Optional<CartItem> existing = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(request.getProductId()))
                .findFirst();

        if (existing.isPresent()) {
            int newQty = existing.get().getQuantity() + request.getQuantity();
            if (newQty > product.getStock()) throw new BadRequestException("Insufficient stock");
            existing.get().setQuantity(newQty);
        } else {
            CartItem item = CartItem.builder()
                    .cart(cart).product(product)
                    .quantity(request.getQuantity())
                    .size(request.getSize())
                    .color(request.getColor())
                    .build();
            cart.getItems().add(item);
        }

        return mapToResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartDto.Response updateItem(String email, Long itemId, CartDto.UpdateItemRequest request) {
        User user = getUser(email);
        Cart cart = getOrCreateCart(user);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        if (request.getQuantity() <= 0) {
            cart.getItems().remove(item);
        } else {
            if (request.getQuantity() > item.getProduct().getStock()) {
                throw new BadRequestException("Insufficient stock");
            }
            item.setQuantity(request.getQuantity());
        }
        return mapToResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartDto.Response removeItem(String email, Long itemId) {
        User user = getUser(email);
        Cart cart = getOrCreateCart(user);
        cart.getItems().removeIf(i -> i.getId().equals(itemId));
        return mapToResponse(cartRepository.save(cart));
    }

    @Transactional
    public void clearCart(String email) {
        User user = getUser(email);
        Cart cart = getOrCreateCart(user);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Cart getOrCreateCart(User user) {
        return cartRepository.findByUserId(user.getId()).orElseGet(() -> {
            Cart newCart = Cart.builder().user(user).build();
            return cartRepository.save(newCart);
        });
    }

    private CartDto.Response mapToResponse(Cart cart) {
        List<CartDto.CartItemDto> items = cart.getItems().stream().map(item -> {
            Product p = item.getProduct();
            String img = (p.getImages() != null && !p.getImages().isEmpty()) ? p.getImages().get(0) : null;
            return CartDto.CartItemDto.builder()
                    .id(item.getId())
                    .productId(p.getId())
                    .productName(p.getName())
                    .productImage(img)
                    .productPrice(p.getPrice())
                    .quantity(item.getQuantity())
                    .subtotal(item.getSubtotal())
                    .availableStock(p.getStock())
                    .build();
        }).toList();

        return CartDto.Response.builder()
                .id(cart.getId())
                .items(items)
                .totalPrice(cart.getTotalPrice())
                .totalItems(cart.getTotalItems())
                .build();
    }
}
