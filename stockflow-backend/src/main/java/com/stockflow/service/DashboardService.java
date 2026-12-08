package com.stockflow.service;

import com.stockflow.dto.DashboardResponse;
import com.stockflow.repository.ProductRepository;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final ProductRepository productRepository;
    public DashboardService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public DashboardResponse getDashboardData(Long organizationId){
    //get total number of products
        Long totalProducts = productRepository.countByOrganization_id(organizationId);

        //get total inventory quantity
        Long totalQuantity = productRepository.getTotalQuantity(organizationId);


        // get total number of low stock products
        Integer defaultThreshold = 5;

        Long lowStockCount = productRepository.countLowStockProducts(
                organizationId,
                defaultThreshold
        );

        return  new DashboardResponse(totalProducts,totalQuantity,lowStockCount);

    }
}
