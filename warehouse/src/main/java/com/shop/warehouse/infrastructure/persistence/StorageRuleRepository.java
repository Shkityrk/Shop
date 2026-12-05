package com.shop.warehouse.infrastructure.persistence;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository of storage_rules — queries of router storage_rules.py.
 */
public interface StorageRuleRepository extends JpaRepository<StorageRuleEntity, Long> {
}
