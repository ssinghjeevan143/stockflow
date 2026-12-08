package com.stockflow.service;

import com.stockflow.dto.ProductRequest;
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

    public ProductService(ProductRepository productRepository, OrganizationRepository organizationRepository) {
        this.productRepository = productRepository;
        this.organizationRepository = organizationRepository;
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts(Long organizationId) {
        return productRepository.findByOrganization_Id(organizationId);
    }

    @Transactional(readOnly = true)
    public Product getProductById(Long productId, Long organizationId) {
        return productRepository.findByIdAndOrganization_Id(productId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
    }

    @Transactional(readOnly = true)
    public List<Product> searchProducts(Long organizationId, String query) {
        return productRepository.searchByOrganization(organizationId, query.trim());
    }

    public Product createProduct(ProductRequest request, Long organizationId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found with ID: " + organizationId));
        if (productRepository.existsByOrganization_IdAndSku(organizationId, request.getSku().trim())) {
            throw duplicateSku(request.getSku());
        }
        Product product = new Product();
        copyRequest(request, product);
        product.setOrganization(organization);
        try {
            return productRepository.saveAndFlush(product);
        } catch (DataIntegrityViolationException ex) {
            if (isSkuConstraintViolation(ex)) throw duplicateSku(request.getSku());
            throw ex;
        }
    }

    public Product updateProduct(Long productId, Long organizationId, ProductRequest request) {
        Product product = getProductById(productId, organizationId);
        if (productRepository.existsByOrganization_IdAndSkuAndIdNot(
                organizationId, request.getSku().trim(), productId)) {
            throw duplicateSku(request.getSku());
        }
        copyRequest(request, product);
        try {
            return productRepository.saveAndFlush(product);
        } catch (DataIntegrityViolationException ex) {
            if (isSkuConstraintViolation(ex)) throw duplicateSku(request.getSku());
            throw ex;
        }
    }

    public Product updateStock(Long productId, Long organizationId, Integer quantityOnHand) {
        Product product = getProductById(productId, organizationId);
        product.setQuantityOnHand(quantityOnHand);
        return productRepository.save(product);
    }

    public void deleteProduct(Long productId, Long organizationId) {
        productRepository.delete(getProductById(productId, organizationId));
    }

    @Transactional(readOnly = true)
    public List<Product> getLowStockProducts(Long organizationId) {
        return productRepository.findLowStockProducts(organizationId, 5);
    }

    private void copyRequest(ProductRequest request, Product product) {
        product.setName(request.getName().trim());
        product.setSku(request.getSku().trim());
        product.setDescription(request.getDescription());
        product.setQuantityOnHand(request.getQuantityOnHand());
        product.setCostPrice(request.getCostPrice());
        product.setSellingPrice(request.getSellingPrice());
        product.setLowStockThreshold(request.getLowStockThreshold());
    }

    private DuplicateSkuException duplicateSku(String sku) {
        return new DuplicateSkuException("SKU already exists in this organization: " + sku);
    }

    private boolean isSkuConstraintViolation(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            String message = cause.getMessage();
            if (message != null && (message.toLowerCase().contains("uk_product_org_sku")
                    || message.toLowerCase().contains("organization_id, sku")
                    || message.toLowerCase().contains("organization_id_sku"))) return true;
        }
        return false;
    }
}
