
package ie.project.inventoryordermanagement.service;

import ie.project.inventoryordermanagement.entity.MovementType;
import ie.project.inventoryordermanagement.entity.Product;
import ie.project.inventoryordermanagement.entity.StockMovement;
import ie.project.inventoryordermanagement.exception.ResourceNotFoundException;
import ie.project.inventoryordermanagement.repository.ProductRepository;
import ie.project.inventoryordermanagement.repository.StockMovementRepository;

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
class StockMovementServiceTest {

    @Mock
    private StockMovementRepository stockMovementRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private StockMovementService stockMovementService;

    private Product product;

    @BeforeEach
    void setUp() {

        product = new Product();
        product.setId(1L);
        product.setName("Laptop");
        product.setSku("LAP-001");
        product.setQuantity(100);
    }

    // Prepare repository responses for successful movements
    private void prepareSuccessfulMovement() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(stockMovementRepository.save(any(StockMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    // Verify that rejected movements do not change inventory
    private void verifyNoStockChanges() {

        assertEquals(100, product.getQuantity());

        verify(productRepository, never())
                .save(any(Product.class));

        verify(stockMovementRepository, never())
                .save(any(StockMovement.class));
    }

    // Test 1: Stock In
    @Test
    void shouldIncreaseStock() {

        prepareSuccessfulMovement();

        StockMovement result = stockMovementService.recordMovement(
                1L, MovementType.STOCK_IN, 50, "New delivery");

        assertEquals(150, product.getQuantity());
        assertEquals(100, result.getQuantityBefore());
        assertEquals(150, result.getQuantityAfter());
        assertEquals(MovementType.STOCK_IN, result.getType());

        verify(productRepository).save(product);
        verify(stockMovementRepository).save(any(StockMovement.class));
    }

    // Test 2: Stock Out
    @Test
    void shouldDecreaseStock() {

        prepareSuccessfulMovement();

        StockMovement result = stockMovementService.recordMovement(
                1L, MovementType.STOCK_OUT, 30, "Customer sale");

        assertEquals(70, product.getQuantity());
        assertEquals(100, result.getQuantityBefore());
        assertEquals(70, result.getQuantityAfter());
    }

    // Test 3: Positive adjustment
    @Test
    void shouldApplyPositiveAdjustment() {

        prepareSuccessfulMovement();

        StockMovement result = stockMovementService.recordMovement(
                1L, MovementType.ADJUSTMENT, 10, "Stock correction");

        assertEquals(110, product.getQuantity());
        assertEquals(100, result.getQuantityBefore());
        assertEquals(110, result.getQuantityAfter());
    }

    // Test 4: Negative adjustment
    @Test
    void shouldApplyNegativeAdjustment() {

        prepareSuccessfulMovement();

        StockMovement result = stockMovementService.recordMovement(
                1L, MovementType.ADJUSTMENT, -20, "Damaged products");

        assertEquals(80, product.getQuantity());
        assertEquals(100, result.getQuantityBefore());
        assertEquals(80, result.getQuantityAfter());
    }

    // Test 5: Insufficient stock
    @Test
    void shouldRejectInsufficientStock() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> stockMovementService.recordMovement(
                        1L, MovementType.STOCK_OUT, 150, "Sale")
        );

        verifyNoStockChanges();
    }

    // Test 6: Zero quantity
    @Test
    void shouldRejectZeroQuantity() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> stockMovementService.recordMovement(
                        1L, MovementType.STOCK_IN, 0, "Delivery")
        );

        verifyNoStockChanges();
    }

    // Test 7: Negative Stock In
    @Test
    void shouldRejectNegativeStockIn() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> stockMovementService.recordMovement(
                        1L, MovementType.STOCK_IN, -10, "Delivery")
        );

        verifyNoStockChanges();
    }

    // Test 8: Negative Stock Out
    @Test
    void shouldRejectNegativeStockOut() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> stockMovementService.recordMovement(
                        1L, MovementType.STOCK_OUT, -10, "Sale")
        );

        verifyNoStockChanges();
    }

    // Test 9: Adjustment resulting in negative inventory
    @Test
    void shouldRejectAdjustmentBelowZero() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> stockMovementService.recordMovement(
                        1L, MovementType.ADJUSTMENT, -150, "Correction")
        );

        verifyNoStockChanges();
    }

    // Test 10: Missing product
    @Test
    void shouldRejectMissingProduct() {

        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> stockMovementService.recordMovement(
                        99L, MovementType.STOCK_IN, 50, "Delivery")
        );

        verifyNoStockChanges();
    }

    // Test 11: Missing movement type
    @Test
    void shouldRejectMissingMovementType() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> stockMovementService.recordMovement(
                        1L, null, 50, "Delivery")
        );

        verifyNoStockChanges();
    }

    // Test 12: Missing quantity
    @Test
    void shouldRejectNullQuantity() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> stockMovementService.recordMovement(
                        1L, MovementType.STOCK_IN, null, "Delivery")
        );

        verifyNoStockChanges();
    }

    // Test 13: Integer overflow protection
    @Test
    void shouldPreventIntegerOverflow() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                ArithmeticException.class,
                () -> stockMovementService.recordMovement(
                        1L, MovementType.STOCK_IN,
                        Integer.MAX_VALUE, "Large delivery")
        );

        verifyNoStockChanges();
    }

    // Test 14: Retrieve movement history
    @Test
    void shouldReturnAllMovements() {

        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setType(MovementType.STOCK_IN);
        movement.setQuantity(50);

        when(stockMovementRepository.findAllByOrderByMovementDateDesc())
                .thenReturn(List.of(movement));

        List<StockMovement> result =
                stockMovementService.getAllMovements();

        assertEquals(1, result.size());
        assertEquals(MovementType.STOCK_IN, result.get(0).getType());

        verify(stockMovementRepository)
                .findAllByOrderByMovementDateDesc();
    }
}
