package com.lifelink.inventory.controller;

import com.lifelink.common.response.ApiResponse;
import com.lifelink.inventory.dto.InventorySummaryResponse;
import com.lifelink.inventory.service.BloodInventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/hospitals/inventory")
@PreAuthorize("hasAnyRole('HOSPITAL', 'ADMIN')")
@Tag(name = "Hospital Blood Inventory", description = "Read-only inventory status endpoints for affiliated hospital facilities")
public class HospitalInventoryController {

    private final BloodInventoryService bloodInventoryService;

    public HospitalInventoryController(BloodInventoryService bloodInventoryService) {
        this.bloodInventoryService = bloodInventoryService;
    }

    @GetMapping("/summary")
    @Operation(summary = "View current available blood bank inventory matrix")
    public ResponseEntity<ApiResponse<List<InventorySummaryResponse>>> getAvailableInventorySummary() {
        return ResponseEntity.ok(ApiResponse.success(bloodInventoryService.getInventorySummary()));
    }
}
