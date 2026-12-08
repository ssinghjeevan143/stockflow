package com.stockflow.service;

import com.stockflow.dto.ProductRequest;
import com.stockflow.entity.Organization;
import com.stockflow.entity.Product;
import com.stockflow.exception.DuplicateSkuException;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.repository.OrganizationRepository;
import com.stockflow.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final OrganizationRepository organizationRepository;
    public ProductService(ProductRepository productRepository,
                          OrganizationRepository organizationRepository) {
        this.productRepository = productRepository;
        this.organizationRepository = organizationRepository;
    }



    //get all products belongs to an organization
    public List<Product> getAllProducts(Long organizationId) {
        return productRepository.findByOrganization_id(organizationId);
    }


    //get a particular product belonging to an organization
    public Product getProductById(Long productId, Long organizationId ) {
        return productRepository
                .findByIdAndOrganization_id(productId, organizationId)
                .orElseThrow(()->new ResourceNotFoundException("Product not found with ID: "+productId));
    }

// create product
    public Product createProduct(ProductRequest productRequest, Long organizationId) {
        Organization organization = organizationRepository
                .findById(organizationId)
                .orElseThrow(()->new ResourceNotFoundException("Organization not found with id: "+organizationId));

        Product product = new Product();
        product.setName(productRequest.getName());
        product.setSku(productRequest.getSku());
        product.setDescription(productRequest.getDescription());
        product.setQuantityOnHand(productRequest.getQuantityOnHand());
        product.setCostPrice(productRequest.getCostPrice());
        product.setSellingPrice(productRequest.getSellingPrice());
        product.setLowStockThreshold(productRequest.getLowStockThreshold());

        product.setOrganization(organization);

        boolean skuExists =
                productRepository.existsByOrganization_IdAndSku(
                        organizationId,
                        productRequest.getSku()
                );

        if (skuExists) {
            throw new DuplicateSkuException(
                    "SKU already exists: " + productRequest.getSku()
            );
        }

        return productRepository.save(product);

    }

    //update product

    public Product updateProduct(Long productId, Long organizationId, Product updatedProduct) {

        // Find existing product
        Product existingProduct = getProductById(productId, organizationId);

        // Check duplicate SKU, excluding current product
        boolean skuExists =
                productRepository.existsByOrganization_IdAndSkuAndIdNot(
                        organizationId,
                        updatedProduct.getSku(),
                        productId
                );

        if (skuExists) {
            throw new DuplicateSkuException(
                    "SKU already exists: " + updatedProduct.getSku()
            );
        }

        // Update product details
        existingProduct.setName(updatedProduct.getName());
        existingProduct.setSku(updatedProduct.getSku());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setQuantityOnHand(updatedProduct.getQuantityOnHand());
        existingProduct.setCostPrice(updatedProduct.getCostPrice());
        existingProduct.setSellingPrice(updatedProduct.getSellingPrice());
        existingProduct.setLowStockThreshold(updatedProduct.getLowStockThreshold());

        return productRepository.save(existingProduct);
    }



    //delete product

    public void deleteProduct(Long productId, Long organizationId){
        Product product = getProductById(productId, organizationId);
        productRepository.delete(product);
    }


    public List<Product>getLowStockProducts(Long organizationId){
        Integer defaultThreshold = 5;

        return productRepository.findLowStockProducts(
                organizationId,
                defaultThreshold
        );
    }
}
