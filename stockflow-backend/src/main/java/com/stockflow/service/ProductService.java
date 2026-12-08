package com.stockflow.service;

import com.stockflow.dto.ProductRequest;
import com.stockflow.dto.ProductResponse;
import com.stockflow.dto.StockQuantityRequest;
import com.stockflow.entity.Organization;
import com.stockflow.entity.Product;
import com.stockflow.exception.DuplicateSkuException;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.repository.OrganizationRepository;
import com.stockflow.repository.ProductRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final OrganizationRepository organizationRepository;

    public ProductService(ProductRepository productRepository,
                          OrganizationRepository organizationRepository) {
        this.productRepository = productRepository;
        this.organizationRepository = organizationRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts(Long organizationId) {
        return productRepository.findByOrganization_Id(organizationId)
                .stream().map(ProductResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long productId, Long organizationId) {
        return ProductResponse.from(findProduct(productId, organizationId));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> searchProducts(Long organizationId, String search) {
        String query = search == null ? "" : search.trim();
        return productRepository.searchByNameOrSku(organizationId, query)
                .stream().map(ProductResponse::from).toList();
    }

    public ProductResponse createProduct(ProductRequest request, Long organizationId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id: " + organizationId));

        if (productRepository.existsByOrganization_IdAndSku(organizationId, request.getSku().trim())) {
            throw new DuplicateSkuException("SKU already exists: " + request.getSku());
        }

        Product product = new Product();
        applyRequest(product, request);
        product.setOrganization(organization);

        try {
            return ProductResponse.from(productRepository.saveAndFlush(product));
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateSkuException("SKU already exists: " + request.getSku());
        }
    }

    public ProductResponse updateProduct(Long productId, Long organizationId, ProductRequest request) {
        Product product = findProduct(productId, organizationId);

        if (productRepository.existsByOrganization_IdAndSkuAndIdNot(
                organizationId, request.getSku().trim(), productId)) {
            throw new DuplicateSkuException("SKU already exists: " + request.getSku());
        }

        applyRequest(product, request);
        try {
            return ProductResponse.from(productRepository.saveAndFlush(product));
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateSkuException("SKU already exists: " + request.getSku());
        }
    }

    public ProductResponse updateStock(Long productId, Long organizationId, StockQuantityRequest request) {
        Product product = findProduct(productId, organizationId);
        product.setQuantityOnHand(request.getQuantity());
        return ProductResponse.from(productRepository.saveAndFlush(product));
    }

    public void deleteProduct(Long productId, Long organizationId) {
        productRepository.delete(findProduct(productId, organizationId));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getLowStockProducts(Long organizationId) {
        return productRepository.findLowStockProducts(organizationId, 5)
                .stream().map(ProductResponse::from).toList();
    }

    private Product findProduct(Long productId, Long organizationId) {
        return productRepository.findByIdAndOrganization_Id(productId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
    }

    private void applyRequest(Product product, ProductRequest request) {
        product.setName(request.getName().trim());
        product.setSku(request.getSku().trim());
        product.setDescription(request.getDescription());
        product.setQuantityOnHand(request.getQuantityOnHand());
        product.setCostPrice(request.getCostPrice());
        product.setSellingPrice(request.getSellingPrice());
        product.setLowStockThreshold(request.getLowStockThreshold());
    }
}
