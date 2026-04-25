package com.luisandro.InventoryManagement.service;

import com.luisandro.InventoryManagement.dto.ProductDtos.ProductRequest;
import com.luisandro.InventoryManagement.dto.ProductDtos.ProductResponse;
import com.luisandro.InventoryManagement.exception.ApiException;
import com.luisandro.InventoryManagement.model.Category;
import com.luisandro.InventoryManagement.model.Product;
import com.luisandro.InventoryManagement.model.Supplier;
import com.luisandro.InventoryManagement.repository.ProductRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final SupplierService supplierService;

    @Transactional
    public ProductResponse create(ProductRequest request) {
        if (productRepository.existsBySkuIgnoreCase(request.sku())) {
            throw new ApiException(HttpStatus.CONFLICT, "SKU is already in use.");
        }
        Product product = new Product();
        apply(product, request);
        productRepository.save(product);
        return toResponse(productRepository.findDetailedById(product.getId()).orElse(product));
    }

    @Transactional
    public ProductResponse update(Long productId, ProductRequest request) {
        Product product = getRequiredEntity(productId);
        if (!product.getSku().equalsIgnoreCase(request.sku()) && productRepository.existsBySkuIgnoreCase(request.sku())) {
            throw new ApiException(HttpStatus.CONFLICT, "SKU is already in use.");
        }
        apply(product, request);
        return toResponse(productRepository.findDetailedById(product.getId()).orElse(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> list() {
        return productRepository.findAllDetailed().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long productId) {
        return toResponse(productRepository.findDetailedById(productId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found.")));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> lowStock() {
        return productRepository.findLowStockProducts().stream().map(this::toResponse).toList();
    }

    public Product getRequiredEntity(Long productId) {
        return productRepository.findDetailedById(productId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found."));
    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                categoryService.toResponse(product.getCategory()),
                supplierService.toResponse(product.getSupplier()),
                product.getUnitPrice(),
                product.getQuantityOnHand(),
                product.getReorderLevel(),
                product.getQuantityOnHand() <= product.getReorderLevel()
        );
    }

    private void apply(Product product, ProductRequest request) {
        Category category = categoryService.getRequiredEntity(request.categoryId());
        Supplier supplier = supplierService.getRequiredEntity(request.supplierId());
        product.setSku(request.sku());
        product.setName(request.name());
        product.setDescription(request.description());
        product.setCategory(category);
        product.setSupplier(supplier);
        product.setUnitPrice(request.unitPrice());
        product.setQuantityOnHand(request.quantityOnHand());
        product.setReorderLevel(request.reorderLevel());
    }
}
