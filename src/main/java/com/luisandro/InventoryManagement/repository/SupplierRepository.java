package com.luisandro.InventoryManagement.repository;

import com.luisandro.InventoryManagement.model.Supplier;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    boolean existsByNameIgnoreCase(String name);

    Optional<Supplier> findByNameIgnoreCase(String name);
}
