package com.shop.cart.application;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shop.common.error.NotFoundException;
import com.shop.cart.infrastructure.persistence.CartItemEntity;
import com.shop.cart.infrastructure.persistence.CartItemRepository;

/**
 * Бизнес-логика cart — перенос cart_service.py
 * (cart/src/application/services/cart_service.py).
 *
 * Строки ошибок дословно из Python (пользовательский контракт через gateway):
 * update/delete -> 404 «Элемент корзины не найден», если item не существует
 * ИЛИ принадлежит другому пользователю (Python фильтрует по id И user_id).
 */
@Service
public class CartService {

    private static final String NOT_FOUND = "Элемент корзины не найден";

    private final CartItemRepository cartItemRepository;

    public CartService(CartItemRepository cartItemRepository) {
        this.cartItemRepository = cartItemRepository;
    }

    /** Эквивалент get_cart_items: все позиции пользователя. */
    public List<CartItemEntity> getCartItems(Integer userId) {
        return cartItemRepository.findByUserId(userId);
    }

    /**
     * Эквивалент add_item_to_cart: merge — если у пользователя уже есть позиция
     * с этим product_id, quantity складывается, иначе создаётся новая строка
     * (создание новой строки = новая операция INSERT, created_at проставляется БД/JPA).
     */
    @Transactional
    public CartItemEntity addItemToCart(Integer userId, Integer productId, Integer quantity) {
        CartItemEntity existing = cartItemRepository.findByUserIdAndProductId(userId, productId).orElse(null);
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            existing.setUpdatedAt(LocalDateTime.now());
            return cartItemRepository.save(existing);
        }
        CartItemEntity item = new CartItemEntity(userId, productId, quantity);
        item.setCreatedAt(LocalDateTime.now());
        return cartItemRepository.save(item);
    }

    /** Эквивалент update_cart_item: set quantity, 404 если нет или чужой. */
    @Transactional
    public CartItemEntity updateCartItem(Integer userId, Integer itemId, Integer quantity) {
        CartItemEntity item = cartItemRepository.findByIdAndUserId(itemId, userId)
                .orElseThrow(() -> new NotFoundException(NOT_FOUND));
        item.setQuantity(quantity);
        item.setUpdatedAt(LocalDateTime.now());
        return cartItemRepository.save(item);
    }

    /** Эквивалент delete_cart_item: 204, 404 если нет или чужой. */
    @Transactional
    public void deleteCartItem(Integer userId, Integer itemId) {
        CartItemEntity item = cartItemRepository.findByIdAndUserId(itemId, userId)
                .orElseThrow(() -> new NotFoundException(NOT_FOUND));
        cartItemRepository.delete(item);
    }
}
