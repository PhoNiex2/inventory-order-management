
package ie.project.inventoryordermanagement.service;

import ie.project.inventoryordermanagement.entity.Product;
import ie.project.inventoryordermanagement.entity.Category;
import ie.project.inventoryordermanagement.repository.ProductRepository;
import ie.project.inventoryordermanagement.repository.CategoryRepository;
import ie.project.inventoryordermanagement.exception.DuplicateResourceException;
import ie.project.inventoryordermanagement.exception.ResourceNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    private Product product;
    private Category category;

    @BeforeEach
    void setUp() {

        category = new Category();
        category.setId(1L);
        category.setName("Electronics");

        product = new Product();
        product.setId(1L);
        product.setName("Laptop");
        product.setSku("LAP-001");
        product.setCategory(category);
    }

    // Test 1: Retrieve all products
    @Test
    void shouldReturnAllProducts() {

        when(productRepository.findAll())
                .thenReturn(List.of(product));

        List<Product> products =
                productService.getAllProducts();

        assertEquals(1, products.size());
        assertEquals("Laptop", products.get(0).getName());

        verify(productRepository).findAll();
    }

    // Test 2: Retrieve product by ID
    @Test
    void shouldReturnProductById() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        Product result = productService.getProductById(1L);

        assertEquals("Laptop", result.getName());
        assertEquals("LAP-001", result.getSku());
    }

    // Test 3: Product not found
    @Test
    void shouldThrowExceptionWhenProductNotFound() {

        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductById(99L)
        );
    }

    // Test 4: Create product successfully
    @Test
    void shouldCreateProduct() {

        when(productRepository.existsBySkuIgnoreCase("LAP-001"))
                .thenReturn(false);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.save(product))
                .thenReturn(product);

        Product result = productService.createProduct(product);

        assertNotNull(result);
        assertEquals("Laptop", result.getName());

        verify(productRepository).save(product);
    }

    // Test 5: Reject duplicate SKU
    @Test
    void shouldRejectDuplicateSku() {

        when(productRepository.existsBySkuIgnoreCase("LAP-001"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> productService.createProduct(product)
        );

        verify(productRepository, never())
                .save(any(Product.class));
    }

    // Test 6: Reject missing category
    @Test
    void shouldRejectMissingCategory() {

        when(productRepository.existsBySkuIgnoreCase("LAP-001"))
                .thenReturn(false);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.createProduct(product)
        );

        verify(productRepository, never())
                .save(any(Product.class));
    }

    // Test 7: Update product successfully
    @Test
    void shouldUpdateProduct() {

        Product updatedProduct = new Product();
        updatedProduct.setName("Gaming Laptop");
        updatedProduct.setSku("LAP-001");
        updatedProduct.setCategory(category);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(productRepository.save(product))
                .thenReturn(product);

        Product result =
                productService.updateProduct(1L, updatedProduct);

        assertEquals("Gaming Laptop", result.getName());

        verify(productRepository).save(product);
    }

    // Test 8: Delete product successfully
    @Test
    void shouldDeleteProduct() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        productService.deleteProduct(1L);

        verify(productRepository).delete(product);
    }

    // Test 9: Retrieve low-stock products
    @Test
    void shouldReturnLowStockProducts() {

        when(productRepository.findLowStockProducts())
                .thenReturn(List.of(product));

        List<Product> result =
                productService.getLowStockProducts();

        assertEquals(1, result.size());

        verify(productRepository).findLowStockProducts();
    }
}
