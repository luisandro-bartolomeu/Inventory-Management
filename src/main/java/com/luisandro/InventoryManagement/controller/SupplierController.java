package com.luisandro.InventoryManagement.controller;

import com.luisandro.InventoryManagement.annotation.Idempotent;
import com.luisandro.InventoryManagement.dto.SupplierDtos.SupplierRequest;
import com.luisandro.InventoryManagement.dto.SupplierDtos.SupplierResponse;
import com.luisandro.InventoryManagement.service.SupplierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
@Tag(name = "Suppliers")
public class SupplierController {

    private final SupplierService supplierService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Idempotent
    @Operation(summary = "Create a supplier")
    public SupplierResponse create(@Valid @RequestBody SupplierRequest request) {
        return supplierService.create(request);
    }

    @GetMapping
    @Operation(summary = "List suppliers")
    public List<SupplierResponse> list() {
        return supplierService.list();
    }
}
