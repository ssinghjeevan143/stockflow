package com.stockflow.controller;

import com.stockflow.dto.ProductRequest;
import com.stockflow.dto.ProductResponse;
import com.stockflow.dto.StockUpdateRequest;
import com.stockflow.entity.Product;
import com.stockflow.security.UserPrincipal;
import com.stockflow.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) { this.productService = productService; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody ProductRequest request,
                                         @AuthenticationPrincipal UserPrincipal principal) {
        return toResponse(productService.createProduct(request, principal.getOrganizationId()));
    }

    @GetMapping
    public List<ProductResponse> getAllProducts(@AuthenticationPrincipal UserPrincipal principal) {
        return productService.getAllProducts(principal.getOrganizationId()).stream().map(this::toResponse).toList();
    }

    @GetMapping("/search")
    public List<ProductResponse> searchProducts(@RequestParam @NotBlank String q,
                                                @AuthenticationPrincipal UserPrincipal principal) {
        return productService.searchProducts(principal.getOrganizationId(), q).stream().map(this::toResponse).toList();
    }

    @GetMapping("/low-stock")
    public List<ProductResponse> getLowStockProducts(@AuthenticationPrincipal UserPrincipal principal) {
        return productService.getLowStockProducts(principal.getOrganizationId()).stream().map(this::toResponse).toList();
    }

    @GetMapping("/{productId}")
    public ProductResponse getProductById(@PathVariable Long productId,
                                          @AuthenticationPrincipal UserPrincipal principal) {
        return toResponse(productService.getProductById(productId, principal.getOrganizationId()));
    }

    @PutMapping("/{productId}")
    public ProductResponse updateProduct(@PathVariable Long productId, @Valid @RequestBody ProductRequest request,
                                         @AuthenticationPrincipal UserPrincipal principal) {
        return toResponse(productService.updateProduct(productId, principal.getOrganizationId(), request));
    }

    @PatchMapping("/{productId}/stock")
    public ProductResponse updateStock(@PathVariable Long productId, @Valid @RequestBody StockUpdateRequest request,
                                       @AuthenticationPrincipal UserPrincipal principal) {
        return toResponse(productService.updateStock(productId, principal.getOrganizationId(), request.quantityOnHand()));
    }

    @DeleteMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long productId, @AuthenticationPrincipal UserPrincipal principal) {
        productService.deleteProduct(productId, principal.getOrganizationId());
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getSku(), product.getDescription(),
                product.getQuantityOnHand(), product.getCostPrice(), product.getSellingPrice(),
                product.getLowStockThreshold(), product.getOrganization().getId(),
                product.getCreatedAt(), product.getUpdatedAt());
    }
}
