
package ie.project.inventoryordermanagement.entity;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ProductValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    private Product product;

    @BeforeAll
    static void initializeValidator() {

        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {

        factory.close();
    }

    @BeforeEach
    void setUp() {

        Category category = new Category();
        category.setId(1L);
        category.setName("Electronics");

        product = new Product();
        product.setName("Laptop");
        product.setSku("LAP-001");
        product.setDescription("Business laptop");
        product.setPrice(new BigDecimal("500.00"));
        product.setQuantity(0);
        product.setReorderLevel(10);
        product.setCategory(category);
    }

    // Helper method to check validation errors
    private void assertInvalidField(
            String fieldName, String expectedMessage) {

        Set<ConstraintViolation<Product>> violations =
                validator.validate(product);

        assertTrue(
                violations.stream().anyMatch(violation ->
                        violation.getPropertyPath().toString()
                                .equals(fieldName)
                                && violation.getMessage()
                                .equals(expectedMessage)),
                "Expected validation error for: " + fieldName
        );
    }

    // Test 1: Valid product
    @Test
    void shouldAcceptValidProduct() {

        assertTrue(validator.validate(product).isEmpty());
    }

    // Test 2: Empty product name
    @Test
    void shouldRejectEmptyProductName() {

        product.setName("");

        assertInvalidField(
                "name",
                "Product name is required"
        );
    }

    // Test 3: Product name exceeds maximum length
    @Test
    void shouldRejectLongProductName() {

        product.setName("A".repeat(151));

        assertInvalidField(
                "name",
                "Product name cannot exceed 150 characters"
        );
    }

    // Test 4: Empty SKU
    @Test
    void shouldRejectEmptySku() {

        product.setSku("");

        assertInvalidField(
                "sku",
                "SKU is required"
        );
    }

    // Test 5: SKU exceeds maximum length
    @Test
    void shouldRejectLongSku() {

        product.setSku("A".repeat(51));

        assertInvalidField(
                "sku",
                "SKU cannot exceed 50 characters"
        );
    }

    // Test 6: Description exceeds maximum length
    @Test
    void shouldRejectLongDescription() {

        product.setDescription("A".repeat(256));

        assertInvalidField(
                "description",
                "Description cannot exceed 255 characters"
        );
    }

    // Test 7: Missing price
    @Test
    void shouldRejectMissingPrice() {

        product.setPrice(null);

        assertInvalidField(
                "price",
                "Price is required"
        );
    }

    // Test 8: Negative price
    @Test
    void shouldRejectNegativePrice() {

        product.setPrice(new BigDecimal("-10.00"));

        assertInvalidField(
                "price",
                "Price must be greater than zero"
        );
    }

    // Test 9: Zero price
    @Test
    void shouldRejectZeroPrice() {

        product.setPrice(BigDecimal.ZERO);

        assertInvalidField(
                "price",
                "Price must be greater than zero"
        );
    }

    // Test 10: Missing reorder level
    @Test
    void shouldRejectMissingReorderLevel() {

        product.setReorderLevel(null);

        assertInvalidField(
                "reorderLevel",
                "Reorder level is required"
        );
    }

    // Test 11: Negative reorder level
    @Test
    void shouldRejectNegativeReorderLevel() {

        product.setReorderLevel(-5);

        assertInvalidField(
                "reorderLevel",
                "Reorder level cannot be negative"
        );
    }

    // Test 12: Missing category
    @Test
    void shouldRejectMissingCategory() {

        product.setCategory(null);

        assertInvalidField(
                "category",
                "Please select a category"
        );
    }
}
