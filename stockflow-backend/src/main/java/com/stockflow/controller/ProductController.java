package com.stockflow.controller;

import com.stockflow.dto.ProductRequest;
import com.stockflow.entity.Product;
import com.stockflow.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public Product createProduct(@Valid @RequestBody ProductRequest productRequest,
                                 @RequestParam Long organizationId
                                 ){
        return productService.createProduct(productRequest, organizationId);
    }

    @GetMapping
    public List<Product> getAllProducts(@RequestParam Long organizationId){
        return productService.getAllProducts(organizationId);
    }


    @GetMapping("/{productId}")
    public Product getProductById(
            @PathVariable Long productId,
            @RequestParam Long organizationId
    ){
        return productService.getProductById(productId, organizationId);
    }


    public Product updateProduct(
            @PathVariable Long productId,
            @RequestParam Long organizationId,
            @Valid @RequestBody ProductRequest productRequest
    ){
        Product updatedProduct = new Product();

        updatedProduct.setName(productRequest.getName());
        updatedProduct.setSku(productRequest.getSku());
        updatedProduct.setDescription(productRequest.getDescription());
        updatedProduct.setQuantityOnHand(productRequest.getQuantityOnHand());
        updatedProduct.setCostPrice(productRequest.getCostPrice());
        updatedProduct.setSellingPrice(productRequest.getSellingPrice());
        updatedProduct.setLowStockThreshold(productRequest.getLowStockThreshold());

        return  productService.updateProduct(productId, organizationId, updatedProduct);
    }

    @DeleteMapping("/{productId}")
    public String deleteProduct( @PathVariable Long productId, @RequestParam Long organizationId){
        productService.deleteProduct(productId, organizationId);

        return "Product deleted successfully";
    }

}
