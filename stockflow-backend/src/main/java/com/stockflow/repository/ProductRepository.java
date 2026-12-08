package com.stockflow.repository;

import com.stockflow.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product,Long> {

    List<Product> findByOrganization_id(Long organizationId);

    Optional<Product> findByIdAndOrganization_id(Long id,
                                                 Long organizationId);


    @Query("""
           SELECT p FROM Product p
           WHERE p.organization.id = :organizationId
           AND p.quantityOnHand <= COALESCE(p.lowStockThreshold, :defaultThreshold)
""")
    List<Product> findLowStockProducts(
           @Param("organizationId") Long organizationId,
           @Param("defaultThreshold") Integer defaultThreshold
    );


    long countByOrganization_id(Long organizationId);

    @Query("""
        SELECT COALESCE(SUM(p.quantityOnHand),0)
        FROM Product p
        WHERE p.organization.id = :organizationId
""")
    Long getTotalQuantity(@Param("organizationId") Long organizationId);


    @Query("""
SELECT COUNT(p)
       FROM Product p
       WHERE p.organization.id = :organizationId
       AND p.quantityOnHand <=
           COALESCE(p.lowStockThreshold, :defaultThreshold)
""")
    Long countLowStockProducts(
            @Param("organizationId") Long organizationId,
            @Param("defaultThreshold") Integer defaultThreshold
    );


    boolean existsByOrganization_IdAndSku(
            Long organizationId,
            String sku
    );


    boolean existsByOrganization_IdAndSkuAndIdNot(
            Long organizationId,
            String sku,
            Long productId
    );

}
