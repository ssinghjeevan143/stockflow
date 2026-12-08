package com.stockflow.service;

import com.stockflow.dto.DashboardResponse;
import com.stockflow.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {
    private final ProductRepository productRepository;
    public DashboardService(ProductRepository productRepository) { this.productRepository = productRepository; }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboardData(Long organizationId) {
        Long totalProducts = productRepository.countByOrganization_Id(organizationId);
        Long totalQuantity = productRepository.getTotalQuantity(organizationId);
        Long lowStockCount = productRepository.countLowStockProducts(organizationId, 5);
        return new DashboardResponse(totalProducts, totalQuantity, lowStockCount);
    }
}
