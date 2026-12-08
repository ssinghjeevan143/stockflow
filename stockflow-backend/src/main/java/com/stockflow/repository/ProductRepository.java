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

    @Query("select p from Product p where p.organization.id = :organizationId and " +
            "(lower(p.name) like lower(concat('%', :query, '%')) or " +
            "lower(p.sku) like lower(concat('%', :query, '%'))) order by p.name")
    List<Product> searchByOrganization(@Param("organizationId") Long organizationId,
                                       @Param("query") String query);

    @Query("select p from Product p where p.organization.id = :organizationId and " +
            "p.quantityOnHand <= coalesce(p.lowStockThreshold, :defaultThreshold)")
    List<Product> findLowStockProducts(@Param("organizationId") Long organizationId,
                                       @Param("defaultThreshold") Integer defaultThreshold);

    long countByOrganization_Id(Long organizationId);

    @Query("select coalesce(sum(p.quantityOnHand), 0) from Product p where p.organization.id = :organizationId")
    Long getTotalQuantity(@Param("organizationId") Long organizationId);

    @Query("select count(p) from Product p where p.organization.id = :organizationId and " +
            "p.quantityOnHand <= coalesce(p.lowStockThreshold, :defaultThreshold)")
    Long countLowStockProducts(@Param("organizationId") Long organizationId,
                               @Param("defaultThreshold") Integer defaultThreshold);

    boolean existsByOrganization_IdAndSku(Long organizationId, String sku);
    boolean existsByOrganization_IdAndSkuAndIdNot(Long organizationId, String sku, Long productId);
}
