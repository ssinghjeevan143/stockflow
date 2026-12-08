package com.stockflow.controller;

import com.stockflow.dto.ProductRequest;
import com.stockflow.dto.ProductResponse;
import com.stockflow.dto.StockQuantityRequest;
import com.stockflow.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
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
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody ProductRequest request,
                                         @AuthenticationPrincipal(expression = "organizationId") Long organizationId) {
        return productService.createProduct(request, organizationId);
    }

    @GetMapping
    public List<ProductResponse> getAllProducts(@AuthenticationPrincipal(expression = "organizationId") Long organizationId,
                                                @RequestParam(required = false) String search) {
        return search == null || search.isBlank()
                ? productService.getAllProducts(organizationId)
                : productService.searchProducts(organizationId, search);
    }

    @GetMapping("/{productId}")
    public ProductResponse getProductById(@PathVariable Long productId,
                                          @AuthenticationPrincipal(expression = "organizationId") Long organizationId) {
        return productService.getProductById(productId, organizationId);
    }

    @PutMapping("/{productId}")
    public ProductResponse updateProduct(@PathVariable Long productId,
                                         @Valid @RequestBody ProductRequest request,
                                         @AuthenticationPrincipal(expression = "organizationId") Long organizationId) {
        return productService.updateProduct(productId, organizationId, request);
    }

    @PatchMapping("/{productId}/stock")
    public ProductResponse updateStock(@PathVariable Long productId,
                                       @Valid @RequestBody StockQuantityRequest request,
                                       @AuthenticationPrincipal(expression = "organizationId") Long organizationId) {
        return productService.updateStock(productId, organizationId, request);
    }

    @DeleteMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long productId,
                              @AuthenticationPrincipal(expression = "organizationId") Long organizationId) {
        productService.deleteProduct(productId, organizationId);
    }
}
