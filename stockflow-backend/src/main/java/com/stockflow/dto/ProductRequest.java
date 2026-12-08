package com.stockflow.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class ProductRequest {

    @NotBlank(message = "product name is required")
    private String name;

    @NotBlank(message = "SKU is required")
    private String sku;


    private String description;

    @NotNull(message = "quantity is required")
    @PositiveOrZero(message = "quantity can not be negative")
    private Integer quantityOnHand = 0;

    @DecimalMin(value = "0.0", message = "cost price prize can not be negative")
    private BigDecimal costPrice;

    @DecimalMin(value = "0.0", message = "selling price can not be negative")
    private BigDecimal sellingPrice;


    @PositiveOrZero(message = "Threshold can not be negative")
    private Integer lowStockThreshold ;


    public ProductRequest() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getQuantityOnHand() {
        return quantityOnHand;
    }

    public void setQuantityOnHand(Integer quantityOnHand) {
        this.quantityOnHand = quantityOnHand;
    }

    public BigDecimal getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(BigDecimal costPrice) {
        this.costPrice = costPrice;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(BigDecimal sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public Integer getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(Integer lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
    }
}
