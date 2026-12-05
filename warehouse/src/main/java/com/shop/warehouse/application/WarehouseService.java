package com.shop.warehouse.application;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shop.common.error.NotFoundException;
import com.shop.warehouse.infrastructure.persistence.StorageRuleEntity;
import com.shop.warehouse.infrastructure.persistence.StorageRuleRepository;
import com.shop.warehouse.infrastructure.persistence.WarehouseEntity;
import com.shop.warehouse.infrastructure.persistence.WarehouseRepository;

/**
 * Бизнес-логика роутеров warehouses.py и storage_rules.py.
 *
 * Строки ошибок дословно из Python (пользовательский контракт через gateway):
 * 404 «Warehouse not found» / «Storage rule not found».
 */
@Service
public class WarehouseService {

    private static final String WAREHOUSE_NOT_FOUND = "Warehouse not found";
    private static final String RULE_NOT_FOUND = "Storage rule not found";

    private final WarehouseRepository warehouseRepository;
    private final StorageRuleRepository storageRuleRepository;

    public WarehouseService(WarehouseRepository warehouseRepository,
                            StorageRuleRepository storageRuleRepository) {
        this.warehouseRepository = warehouseRepository;
        this.storageRuleRepository = storageRuleRepository;
    }

    // --- warehouses ---

    public WarehouseEntity createWarehouse(String name, String address, String workingHours) {
        WarehouseEntity warehouse = new WarehouseEntity(name, address, workingHours);
        return warehouseRepository.save(warehouse);
    }

    public List<WarehouseEntity> listWarehouses() {
        return warehouseRepository.findAll();
    }

    public WarehouseEntity getWarehouse(Long id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(WAREHOUSE_NOT_FOUND));
    }

    @Transactional
    public void deleteWarehouse(Long id) {
        WarehouseEntity warehouse = getWarehouse(id);
        warehouseRepository.delete(warehouse);
    }

    // --- storage rules ---

    public StorageRuleEntity createStorageRule(String name, String description,
                                               boolean isHazardous, boolean isOversized,
                                               Double tempMin, Double tempMax) {
        StorageRuleEntity rule = new StorageRuleEntity(name, description, isHazardous,
                isOversized, tempMin, tempMax);
        return storageRuleRepository.save(rule);
    }

    public List<StorageRuleEntity> listStorageRules() {
        return storageRuleRepository.findAll();
    }

    @Transactional
    public void deleteStorageRule(Long id) {
        StorageRuleEntity rule = storageRuleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(RULE_NOT_FOUND));
        storageRuleRepository.delete(rule);
    }
}
