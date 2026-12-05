package com.shop.product.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Репозиторий таблицы product. Имя проверяется точным сравнением
 * (ProductORM.name == name в Python-репозитории), поэтому existsByName
 * — регистрозависимое точное совпадение, как в Python.
 */
public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    Optional<ProductEntity> findByName(String name);

    /**
     * Пагинация как в Python: OFFSET skip LIMIT limit, порядок по id.
     */
    @Query("""
            select e from ProductEntity e
            order by e.id
            limit :limit
            offset :skip
            """)
    List<ProductEntity> fetchPage(@Param("skip") long skip, @Param("limit") int limit);
}
