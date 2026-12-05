package com.shop.product.application;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shop.common.error.NotFoundException;
import com.shop.product.domain.Product;
import com.shop.product.error.BadRequestException;
import com.shop.product.infrastructure.persistence.ProductEntity;
import com.shop.product.infrastructure.persistence.ProductRepository;

/**
 * Бизнес-логика product — перенос product_service.py
 * (product/src/application/service/product_service.py).
 */
@Service
public class ProductService {

    private static final String NAME_TAKEN = "Product with this name already exists";
    private static final String NOT_FOUND = "Product not found";

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /** Эквивалент read_products: OFFSET skip LIMIT limit. */
    public List<Product> readProducts(long skip, int limit) {
        return productRepository.fetchPage(skip, limit).stream()
                .map(ProductEntity::toDomain)
                .toList();
    }

    /** Эквивалент create_product: имя занято -> 400. */
    @Transactional
    public Product createProduct(Product domain) {
        if (productRepository.existsByName(domain.name())) {
            throw new BadRequestException(NAME_TAKEN);
        }
        return productRepository.save(ProductEntity.from(domain)).toDomain();
    }

    /** Эквивалент update_product: нет -> 404; имя занято другим -> 400. */
    @Transactional
    public Product updateProduct(long id, Product domain) {
        ProductEntity existing = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(NOT_FOUND));
        if (productRepository.existsByNameAndIdNot(domain.name(), id)) {
            throw new BadRequestException(NAME_TAKEN);
        }
        existing.updateFrom(domain);
        return productRepository.save(existing).toDomain();
    }

    /** Эквивалент verify_product: found product or empty. */
    public Optional<Product> verifyProduct(String name) {
        return productRepository.findByName(name)
                .map(ProductEntity::toDomain);
    }

    /** Эквивалент info_product: {"product": {...}} или 404. */
    public Product infoProduct(long id) {
        return productRepository.findById(id)
                .map(ProductEntity::toDomain)
                .orElseThrow(() -> new NotFoundException(NOT_FOUND));
    }
}
