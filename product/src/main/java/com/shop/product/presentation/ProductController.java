package com.shop.product.presentation;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import com.shop.product.application.ProductService;
import com.shop.product.domain.Product;
import com.shop.product.presentation.dto.ProductCreateRequest;
import com.shop.product.presentation.dto.ProductInfoResponse;
import com.shop.product.presentation.dto.ProductResponse;
import com.shop.product.presentation.dto.VerifyResponse;

/**
 * Роутеры product — перенос add.py, list.py, update.py, verify.py, info.py
 * (все под /product).
 */
@RestController
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** GET /product/list?skip&limit — список товаров с пагинацией. */
    @GetMapping("/product/list")
    public List<ProductResponse> list(
            @RequestParam(name = "skip", defaultValue = "0") long skip,
            @RequestParam(name = "limit", defaultValue = "100") int limit) {
        return productService.readProducts(skip, limit).stream()
                .map(this::toResponse)
                .toList();
    }

    /** POST /product/add — 400 если имя занято. */
    @PostMapping("/product/add")
    public ProductResponse add(@Valid @RequestBody ProductCreateRequest request) {
        Product domain = toDomain(null, request);
        return toResponse(productService.createProduct(domain));
    }

    /** PUT /product/update/{id} — 404 if not found; 400 if name taken. */
    @PutMapping("/product/update/{id}")
    public ProductResponse update(
            @PathVariable long id,
            @Valid @RequestBody ProductCreateRequest request) {
        Product domain = toDomain(id, request);
        return toResponse(productService.updateProduct(id, domain));
    }

    /** GET /product/verify/{name} — {exists, id, name}. */
    @GetMapping("/product/verify/{name}")
    public VerifyResponse verify(@PathVariable String name) {
        return productService.verifyProduct(name)
                .map(p -> new VerifyResponse(true, p.id(), p.name()))
                .orElse(new VerifyResponse(false, null, null));
    }

    /** GET /product/info/{id} — {"product": {...}} или 404. */
    @GetMapping("/product/info/{id}")
    public ProductInfoResponse info(@PathVariable long id) {
        return new ProductInfoResponse(toResponse(productService.infoProduct(id)));
    }

    private Product toDomain(Long id, ProductCreateRequest r) {
        return new Product(id, r.name(), r.short_description(), r.full_description(),
                r.composition(), r.weight(), r.price(), r.photo(), r.storage_rule_id());
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(p.id(), p.name(), p.shortDescription(), p.fullDescription(),
                p.composition(), p.weight(), p.price(), p.photo(), p.storageRuleId());
    }
}
