package com.luisandro.InventoryManagement.repository;

import com.luisandro.InventoryManagement.model.Product;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsBySkuIgnoreCase(String sku);

    @Query("""
            select p
            from Product p
            join fetch p.category
            join fetch p.supplier
            order by p.name
            """)
    List<Product> findAllDetailed();

    @Query("""
            select p
            from Product p
            join fetch p.category
            join fetch p.supplier
            where p.id = :productId
            """)
    Optional<Product> findDetailedById(@Param("productId") Long productId);

    @Query("""
            select p
            from Product p
            join fetch p.category
            join fetch p.supplier
            where p.quantityOnHand <= p.reorderLevel
            order by p.quantityOnHand asc
            """)
    List<Product> findLowStockProducts();
}
