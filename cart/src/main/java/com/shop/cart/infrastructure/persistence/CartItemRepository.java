package com.shop.cart.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Репозиторий таблицы cart_items — методы повторяют запросы Python-репозитория
 * (cart/src/infrastructure/db/repositories/cart.py): по user_id, по паре
 * user_id + product_id (merge в add), по паре id + user_id (ownership в
 * update/delete — чужой item ведёт себя как несуществующий).
 */
public interface CartItemRepository extends JpaRepository<CartItemEntity, Integer> {

    /** Эквивалент get_cart_items_by_user_id. */
    List<CartItemEntity> findByUserId(Integer userId);

    /** Эквивалент get_cart_item_by_product_id: поиск для merge в add. */
    Optional<CartItemEntity> findByUserIdAndProductId(Integer userId, Integer productId);

    /** Эквивалент get_cart_item_by_id(item_id, user_id): ownership-проверка. */
    Optional<CartItemEntity> findByIdAndUserId(Integer id, Integer userId);
}
