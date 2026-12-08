package com.stockflow.dto;

public class DashboardResponse {

    private Long totalProducts;
    private Long totalQuantity;
    private Long lowStockCount;

    public DashboardResponse(){}

    public DashboardResponse(Long totalProducts,
                             Long totalQuantity,
                             Long lowStockCount) {
        this.totalProducts = totalProducts;
        this.totalQuantity = totalQuantity;
        this.lowStockCount = lowStockCount;

    }

    public Long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(Long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public Long getLowStockCount() {
        return lowStockCount;
    }

    public void setLowStockCount(Long lowStockCount) {
        this.lowStockCount = lowStockCount;
    }

    public Long getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(Long totalQuantity) {
        this.totalQuantity = totalQuantity;
    }
}
