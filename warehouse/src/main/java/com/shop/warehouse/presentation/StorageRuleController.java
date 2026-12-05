package com.shop.warehouse.presentation;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.shop.warehouse.application.WarehouseService;
import com.shop.warehouse.infrastructure.persistence.StorageRuleEntity;
import com.shop.warehouse.presentation.dto.StatusResponse;
import com.shop.warehouse.presentation.dto.StorageRuleCreateRequest;
import com.shop.warehouse.presentation.dto.StorageRuleResponse;

/**
 * Router storage_rules.py, all under /warehouse.
 * POST returns 200 (FastAPI default), DELETE returns {"status": "deleted"}.
 */
@RestController
@RequestMapping("/warehouse")
public class StorageRuleController {

    private final WarehouseService service;

    public StorageRuleController(WarehouseService service) {
        this.service = service;
    }

    /** POST /storage-rules/ -> StorageRuleRead. */
    @PostMapping({"/storage-rules", "/storage-rules/"})
    public StorageRuleResponse create(@Valid @RequestBody StorageRuleCreateRequest request) {
        StorageRuleEntity rule = service.createStorageRule(
                request.name(),
                request.description(),
                Boolean.TRUE.equals(request.is_hazardous()),
                Boolean.TRUE.equals(request.is_oversized()),
                request.temp_min(),
                request.temp_max());
        return toResponse(rule);
    }

    /** GET /storage-rules/ -> list of StorageRuleRead. */
    @GetMapping({"/storage-rules", "/storage-rules/"})
    public List<StorageRuleResponse> list() {
        return service.listStorageRules().stream().map(this::toResponse).toList();
    }

    /** DELETE /storage-rules/{rule_id} -> {"status": "deleted"}; 404 if missing. */
    @DeleteMapping("/storage-rules/{rule_id}")
    public StatusResponse delete(@PathVariable("rule_id") Long ruleId) {
        service.deleteStorageRule(ruleId);
        return new StatusResponse("deleted");
    }

    private StorageRuleResponse toResponse(StorageRuleEntity rule) {
        return new StorageRuleResponse(rule.getId(), rule.getName(), rule.getDescription(),
                rule.isHazardous(), rule.isOversized(), rule.getTempMin(), rule.getTempMax());
    }
}
