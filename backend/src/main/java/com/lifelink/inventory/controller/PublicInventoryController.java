package com.lifelink.inventory.controller;

import com.lifelink.common.response.ApiResponse;
import com.lifelink.inventory.dto.InventorySummaryResponse;
import com.lifelink.inventory.service.BloodInventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
@Tag(name = "Public Blood Inventory", description = "Public metrics and summary probes for landing page")
public class PublicInventoryController {

    private final BloodInventoryService bloodInventoryService;

    public PublicInventoryController(BloodInventoryService bloodInventoryService) {
        this.bloodInventoryService = bloodInventoryService;
    }

    @GetMapping("/public-summary")
    @Operation(summary = "View public blood bank inventory counts", description = "Anonymous aggregate stock statistics for public display.")
    public ResponseEntity<ApiResponse<List<InventorySummaryResponse>>> getPublicSummary() {
        return ResponseEntity.ok(ApiResponse.success(bloodInventoryService.getInventorySummary()));
    }
}
