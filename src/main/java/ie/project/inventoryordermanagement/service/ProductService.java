
package ie.project.inventoryordermanagement.service;

import ie.project.inventoryordermanagement.entity.Product;
import ie.project.inventoryordermanagement.entity.Category;
import ie.project.inventoryordermanagement.repository.ProductRepository;
import ie.project.inventoryordermanagement.repository.CategoryRepository;
import ie.project.inventoryordermanagement.exception.DuplicateResourceException;
import ie.project.inventoryordermanagement.exception.ResourceNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    // Application logger
    private static final Logger logger =
            LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // Get low-stock products
    public List<Product> getLowStockProducts() {

        logger.debug("Retrieving low-stock products");

        return productRepository.findLowStockProducts();
    }

    // Get all products
    public List<Product> getAllProducts() {

        logger.debug("Retrieving all products");

        return productRepository.findAll();
    }

    // Get product by ID
    public Product getProductById(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() -> {

                    logger.warn("Product not found. ID: {}", id);

                    return new ResourceNotFoundException(
                            "Product not found with ID: " + id);
                });
    }

    // Create product
    public Product createProduct(Product product) {

        if (productRepository.existsBySkuIgnoreCase(product.getSku())) {

            logger.warn("Product creation rejected: duplicate SKU");

            throw new DuplicateResourceException(
                    "A product with this SKU already exists.");
        }

        Long categoryId = product.getCategory().getId();

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> {

                    logger.warn("Category not found. ID: {}", categoryId);

                    return new ResourceNotFoundException(
                            "Category not found with ID: " + categoryId);
                });

        product.setCategory(category);

        Product savedProduct = productRepository.save(product);

        logger.info("Product created successfully. ID: {}",
                savedProduct.getId());

        return savedProduct;
    }

    // Update product
    public Product updateProduct(Long id, Product updatedProduct) {

        Product existingProduct = getProductById(id);

        // Check whether the new SKU belongs to another product
        if (!existingProduct.getSku().equalsIgnoreCase(updatedProduct.getSku())
                && productRepository.existsBySkuIgnoreCase(updatedProduct.getSku())) {

            logger.warn("Product update rejected: duplicate SKU. Product ID: {}",
                    id);

            throw new DuplicateResourceException(
                    "A product with this SKU already exists.");
        }

        // Verify that the selected category exists
        Long categoryId = updatedProduct.getCategory().getId();

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> {

                    logger.warn("Category not found. ID: {}", categoryId);

                    return new ResourceNotFoundException(
                            "Category not found with ID: " + categoryId);
                });

        existingProduct.setName(updatedProduct.getName());
        existingProduct.setSku(updatedProduct.getSku());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setReorderLevel(updatedProduct.getReorderLevel());
        existingProduct.setCategory(category);

        Product savedProduct = productRepository.save(existingProduct);

        logger.info("Product updated successfully. ID: {}",
                savedProduct.getId());

        return savedProduct;
    }

    // Delete product
    public void deleteProduct(Long id) {

        Product product = getProductById(id);

        productRepository.delete(product);

        logger.info("Product deleted successfully. ID: {}", id);
    }
}
