package com.luisandro.InventoryManagement.controller;

import com.luisandro.InventoryManagement.annotation.Idempotent;
import com.luisandro.InventoryManagement.annotation.RateLimit;
import com.luisandro.InventoryManagement.dto.ProductDtos.ProductRequest;
import com.luisandro.InventoryManagement.dto.ProductDtos.ProductResponse;
import com.luisandro.InventoryManagement.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Products")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Idempotent
    @Operation(summary = "Create a product")
    public ProductResponse create(@Valid @RequestBody ProductRequest request) {
        return productService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a product")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return productService.update(id, request);
    }

    @GetMapping
    @RateLimit(requests = 60, seconds = 60)
    @Operation(summary = "List products")
    public List<ProductResponse> list() {
        return productService.list();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by id")
    public ProductResponse get(@PathVariable Long id) {
        return productService.get(id);
    }

    @GetMapping("/low-stock")
    @Operation(summary = "List low stock products")
    public List<ProductResponse> lowStock() {
        return productService.lowStock();
    }
}
