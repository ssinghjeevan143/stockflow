package com.stockflow.repository;

import com.stockflow.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByOrganization_Id(Long organizationId);

    Optional<Product> findByIdAndOrganization_Id(Long id, Long organizationId);

    @Query("""
           SELECT p FROM Product p
           WHERE p.organization.id = :organizationId
             AND (LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                  OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :search, '%')))
           ORDER BY p.name ASC
           """)
    List<Product> searchByNameOrSku(
            @Param("organizationId") Long organizationId,
            @Param("search") String search
    );

    @Query("""
           SELECT p FROM Product p
           WHERE p.organization.id = :organizationId
             AND p.quantityOnHand <= COALESCE(p.lowStockThreshold, :defaultThreshold)
           """)
    List<Product> findLowStockProducts(
            @Param("organizationId") Long organizationId,
            @Param("defaultThreshold") Integer defaultThreshold
    );

    long countByOrganization_Id(Long organizationId);

    @Query("""
           SELECT COALESCE(SUM(p.quantityOnHand), 0)
           FROM Product p
           WHERE p.organization.id = :organizationId
           """)
    Long getTotalQuantity(@Param("organizationId") Long organizationId);

    @Query("""
           SELECT COUNT(p)
           FROM Product p
           WHERE p.organization.id = :organizationId
             AND p.quantityOnHand <= COALESCE(p.lowStockThreshold, :defaultThreshold)
           """)
    Long countLowStockProducts(
            @Param("organizationId") Long organizationId,
            @Param("defaultThreshold") Integer defaultThreshold
    );

    boolean existsByOrganization_IdAndSku(Long organizationId, String sku);

    boolean existsByOrganization_IdAndSkuAndIdNot(Long organizationId, String sku, Long productId);
}
