package com.luisandro.InventoryManagement.service;

import com.luisandro.InventoryManagement.dto.SupplierDtos.SupplierRequest;
import com.luisandro.InventoryManagement.dto.SupplierDtos.SupplierResponse;
import com.luisandro.InventoryManagement.exception.ApiException;
import com.luisandro.InventoryManagement.model.Supplier;
import com.luisandro.InventoryManagement.repository.SupplierRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;

    @Transactional
    public SupplierResponse create(SupplierRequest request) {
        if (supplierRepository.existsByNameIgnoreCase(request.name())) {
            throw new ApiException(HttpStatus.CONFLICT, "Supplier name is already in use.");
        }
        Supplier supplier = new Supplier();
        supplier.setName(request.name());
        supplier.setContactEmail(request.contactEmail());
        supplier.setContactPhone(request.contactPhone());
        supplierRepository.save(supplier);
        return toResponse(supplier);
    }

    @Transactional(readOnly = true)
    public List<SupplierResponse> list() {
        return supplierRepository.findAll().stream().map(this::toResponse).toList();
    }

    public Supplier getRequiredEntity(Long supplierId) {
        return supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Supplier not found."));
    }

    public SupplierResponse toResponse(Supplier supplier) {
        return new SupplierResponse(supplier.getId(), supplier.getName(), supplier.getContactEmail(), supplier.getContactPhone());
    }
}
