package com.luisandro.InventoryManagement.repository;

import com.luisandro.InventoryManagement.model.StockMovement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    @Query("""
            select sm
            from StockMovement sm
            join fetch sm.product p
            join fetch p.category
            join fetch p.supplier
            join fetch sm.performedBy
            order by sm.createdAt desc
            """)
    List<StockMovement> findAllDetailed();

    @Query("""
            select sm
            from StockMovement sm
            join fetch sm.product p
            join fetch p.category
            join fetch p.supplier
            join fetch sm.performedBy
            where sm.product.id = :productId
            order by sm.createdAt desc
            """)
    List<StockMovement> findDetailedByProductId(@Param("productId") Long productId);
}
