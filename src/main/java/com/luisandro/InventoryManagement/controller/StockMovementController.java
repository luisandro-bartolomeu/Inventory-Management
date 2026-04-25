package com.luisandro.InventoryManagement.controller;

import com.luisandro.InventoryManagement.annotation.Idempotent;
import com.luisandro.InventoryManagement.auth.AuthenticatedUser;
import com.luisandro.InventoryManagement.dto.MovementDtos.StockMovementRequest;
import com.luisandro.InventoryManagement.dto.MovementDtos.StockMovementResponse;
import com.luisandro.InventoryManagement.service.StockMovementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stock-movements")
@RequiredArgsConstructor
@Tag(name = "Stock Movements")
public class StockMovementController {

    private final StockMovementService stockMovementService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Idempotent
    @Operation(summary = "Create a stock movement")
    public StockMovementResponse create(@AuthenticationPrincipal AuthenticatedUser user,
                                        @Valid @RequestBody StockMovementRequest request) {
        return stockMovementService.create(user, request);
    }

    @GetMapping
    @Operation(summary = "List stock movements")
    public List<StockMovementResponse> listAll() {
        return stockMovementService.listAll();
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "List stock movements for a product")
    public List<StockMovementResponse> byProduct(@PathVariable Long productId) {
        return stockMovementService.byProduct(productId);
    }
}
