package com.shop.cart.presentation;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import com.shop.cart.application.CartService;
import com.shop.cart.infrastructure.persistence.CartItemEntity;
import com.shop.cart.presentation.dto.CartItemCreateRequest;
import com.shop.cart.presentation.dto.CartItemResponse;

/**
 * Роуты cart — перенос add.py, update.py, delete.py
 * (cart/src/presentation/routers), все под /cart.
 */
@RestController
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /** GET /cart — список позиций {id, product_id, quantity, user_id}. */
    @GetMapping("/cart")
    public List<CartItemResponse> list(@CurrentUserId Integer userId) {
        return cartService.getCartItems(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    /** POST /cart/add -> 201 (merge: quantity складывается при повторе product_id). */
    @PostMapping("/cart/add")
    @ResponseStatus(HttpStatus.CREATED)
    public CartItemResponse add(@CurrentUserId Integer userId, @Valid @RequestBody CartItemCreateRequest request) {
        Integer quantity = request.quantity() == null ? Integer.valueOf(1) : request.quantity();
        CartItemEntity item = cartService.addItemToCart(userId, request.product_id(), quantity);
        return toResponse(item);
    }

    /** PUT /cart/update/{item_id} -> 200; 404 если item нет или чужой. */
    @PutMapping("/cart/update/{item_id}")
    public CartItemResponse update(
            @PathVariable("item_id") Integer itemId,
            @CurrentUserId Integer userId,
            @Valid @RequestBody CartItemCreateRequest request) {
        Integer quantity = request.quantity() == null ? Integer.valueOf(1) : request.quantity();
        CartItemEntity item = cartService.updateCartItem(userId, itemId, quantity);
        return toResponse(item);
    }

    /** DELETE /cart/delete/{item_id} -> 204; 404 если item нет или чужой. */
    @DeleteMapping("/cart/delete/{item_id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable("item_id") Integer itemId,
            @CurrentUserId Integer userId) {
        cartService.deleteCartItem(userId, itemId);
    }

    private CartItemResponse toResponse(CartItemEntity item) {
        return new CartItemResponse(item.getId(), item.getProductId(), item.getQuantity(), item.getUserId());
    }
}
