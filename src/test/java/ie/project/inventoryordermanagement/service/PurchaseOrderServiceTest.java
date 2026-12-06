
package ie.project.inventoryordermanagement.service;

import ie.project.inventoryordermanagement.entity.*;
import ie.project.inventoryordermanagement.repository.*;
import ie.project.inventoryordermanagement.dto.PurchaseOrderRequest;
import ie.project.inventoryordermanagement.dto.PurchaseOrderItemRequest;
import ie.project.inventoryordermanagement.exception.ResourceNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PurchaseOrderServiceTest {

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockMovementService stockMovementService;

    @InjectMocks
    private PurchaseOrderService purchaseOrderService;

    private PurchaseOrder order;
    private Supplier supplier;
    private Product product;

    @BeforeEach
    void setUp() {

        supplier = new Supplier();

        product = new Product();
        product.setId(1L);
        product.setName("Laptop");
        product.setQuantity(100);

        order = new PurchaseOrder();
        order.setId(1L);
        order.setSupplier(supplier);
        order.setStatus(PurchaseOrderStatus.PENDING);
    }

    // Prepare an existing purchase order
    private void prepareExistingOrder() {

        when(purchaseOrderRepository.findByIdWithItems(1L))
                .thenReturn(Optional.of(order));
    }

    // Simulate saving an order
    private void prepareSave() {

        when(purchaseOrderRepository.save(any(PurchaseOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    // Add a sample item to the order
    private void addSampleItem() {

        PurchaseOrderItem item = new PurchaseOrderItem();

        item.setProduct(product);
        item.setQuantity(10);
        item.setUnitPrice(new BigDecimal("500.00"));

        order.addItem(item);
    }

    // Test 1: Retrieve all purchase orders
    @Test
    void shouldReturnAllPurchaseOrders() {

        when(purchaseOrderRepository.findAllByOrderByOrderDateDesc())
                .thenReturn(List.of(order));

        List<PurchaseOrder> result =
                purchaseOrderService.getAllPurchaseOrders();

        assertEquals(1, result.size());
        assertEquals(PurchaseOrderStatus.PENDING,
                result.get(0).getStatus());
    }

    // Test 2: Missing purchase order
    @Test
    void shouldRejectMissingPurchaseOrder() {

        when(purchaseOrderRepository.findByIdWithItems(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> purchaseOrderService.getPurchaseOrderById(99L)
        );
    }

    // Test 3: Create purchase order
    @Test
    void shouldCreatePurchaseOrder() {

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(supplier));

        prepareSave();

        PurchaseOrder result =
                purchaseOrderService.createPurchaseOrder(1L);

        assertNotNull(result);
        assertEquals(PurchaseOrderStatus.PENDING, result.getStatus());
        assertEquals(supplier, result.getSupplier());

        verify(purchaseOrderRepository)
                .save(any(PurchaseOrder.class));

        verifyNoInteractions(stockMovementService);
    }

    // Test 4: Invalid supplier
    @Test
    void shouldRejectMissingSupplier() {

        when(supplierRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> purchaseOrderService.createPurchaseOrder(99L)
        );

        verify(purchaseOrderRepository, never())
                .save(any(PurchaseOrder.class));
    }

    // Test 5: Add product to order
    @Test
    void shouldAddProductToOrder() {

        prepareExistingOrder();
        prepareSave();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        PurchaseOrder result =
                purchaseOrderService.addProductToOrder(
                        1L, 1L, 10, new BigDecimal("500.00"));

        assertEquals(1, result.getItems().size());

        PurchaseOrderItem item =
                result.getItems().iterator().next();

        assertEquals(product, item.getProduct());
        assertEquals(10, item.getQuantity());
        assertEquals(new BigDecimal("500.00"), item.getUnitPrice());

        verify(purchaseOrderRepository).save(order);
        verifyNoInteractions(stockMovementService);
    }

    // Test 6: Invalid quantity
    @Test
    void shouldRejectInvalidQuantity() {

        prepareExistingOrder();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> purchaseOrderService.addProductToOrder(
                        1L, 1L, 0, new BigDecimal("500.00"))
        );

        assertTrue(order.getItems().isEmpty());

        verify(purchaseOrderRepository, never())
                .save(any(PurchaseOrder.class));
    }

    // Test 7: Invalid unit price
    @Test
    void shouldRejectInvalidUnitPrice() {

        prepareExistingOrder();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> purchaseOrderService.addProductToOrder(
                        1L, 1L, 10, BigDecimal.ZERO)
        );

        assertTrue(order.getItems().isEmpty());

        verify(purchaseOrderRepository, never())
                .save(any(PurchaseOrder.class));
    }

    // Test 8: Receive purchase order
    @Test
    void shouldReceivePurchaseOrder() {

        prepareExistingOrder();
        prepareSave();
        addSampleItem();

        PurchaseOrder result =
                purchaseOrderService.receivePurchaseOrder(1L);

        assertEquals(PurchaseOrderStatus.RECEIVED,
                result.getStatus());

        verify(stockMovementService).recordMovement(
                1L,
                MovementType.STOCK_IN,
                10,
                "Purchase Order #1 received"
        );

        verify(purchaseOrderRepository).save(order);
    }

    // Test 9: Reject empty purchase order
    @Test
    void shouldRejectReceivingEmptyOrder() {

        prepareExistingOrder();

        assertThrows(
                IllegalArgumentException.class,
                () -> purchaseOrderService.receivePurchaseOrder(1L)
        );

        assertEquals(PurchaseOrderStatus.PENDING,
                order.getStatus());

        verifyNoInteractions(stockMovementService);

        verify(purchaseOrderRepository, never())
                .save(any(PurchaseOrder.class));
    }

    // Test 10: Prevent receiving an order twice
    @Test
    void shouldRejectAlreadyReceivedOrder() {

        order.setStatus(PurchaseOrderStatus.RECEIVED);

        prepareExistingOrder();
        addSampleItem();

        assertThrows(
                IllegalArgumentException.class,
                () -> purchaseOrderService.receivePurchaseOrder(1L)
        );

        verifyNoInteractions(stockMovementService);

        verify(purchaseOrderRepository, never())
                .save(any(PurchaseOrder.class));
    }

    // Test 11: Cancel pending order
    @Test
    void shouldCancelPendingOrder() {

        prepareExistingOrder();
        prepareSave();

        PurchaseOrder result =
                purchaseOrderService.cancelPurchaseOrder(1L);

        assertEquals(PurchaseOrderStatus.CANCELLED,
                result.getStatus());

        verify(purchaseOrderRepository).save(order);
        verifyNoInteractions(stockMovementService);
    }

    // Test 12: Prevent cancellation of received order
    @Test
    void shouldRejectCancellingReceivedOrder() {

        order.setStatus(PurchaseOrderStatus.RECEIVED);

        prepareExistingOrder();

        assertThrows(
                IllegalArgumentException.class,
                () -> purchaseOrderService.cancelPurchaseOrder(1L)
        );

        assertEquals(PurchaseOrderStatus.RECEIVED,
                order.getStatus());

        verify(purchaseOrderRepository, never())
                .save(any(PurchaseOrder.class));

        verifyNoInteractions(stockMovementService);
    }

    // Test 13: Prevent receiving cancelled order
    @Test
    void shouldRejectReceivingCancelledOrder() {

        order.setStatus(PurchaseOrderStatus.CANCELLED);

        prepareExistingOrder();
        addSampleItem();

        assertThrows(
                IllegalArgumentException.class,
                () -> purchaseOrderService.receivePurchaseOrder(1L)
        );

        verifyNoInteractions(stockMovementService);

        verify(purchaseOrderRepository, never())
                .save(any(PurchaseOrder.class));
    }

    // Test 14: Create complete order with multiple products
    @Test
    void shouldCreateCompletePurchaseOrder() {

        Product secondProduct = new Product();
        secondProduct.setId(2L);
        secondProduct.setName("Keyboard");

        PurchaseOrderRequest request =
                mock(PurchaseOrderRequest.class);

        PurchaseOrderItemRequest firstItem =
                mock(PurchaseOrderItemRequest.class);

        PurchaseOrderItemRequest secondItem =
                mock(PurchaseOrderItemRequest.class);

        when(request.getSupplierId()).thenReturn(1L);

        when(request.getItems())
                .thenReturn(List.of(firstItem, secondItem));

        when(firstItem.getProductId()).thenReturn(1L);
        when(firstItem.getQuantity()).thenReturn(10);
        when(firstItem.getUnitPrice())
                .thenReturn(new BigDecimal("500.00"));

        when(secondItem.getProductId()).thenReturn(2L);
        when(secondItem.getQuantity()).thenReturn(20);
        when(secondItem.getUnitPrice())
                .thenReturn(new BigDecimal("25.00"));

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(supplier));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.findById(2L))
                .thenReturn(Optional.of(secondProduct));

        prepareSave();

        PurchaseOrder result =
                purchaseOrderService.createCompletePurchaseOrder(request);

        assertEquals(2, result.getItems().size());

        assertEquals(PurchaseOrderStatus.PENDING,
                result.getStatus());

        assertEquals(supplier, result.getSupplier());

        assertTrue(result.getItems().stream()
                .anyMatch(item ->
                        item.getProduct() == product
                                && item.getQuantity() == 10));

        assertTrue(result.getItems().stream()
                .anyMatch(item ->
                        item.getProduct() == secondProduct
                                && item.getQuantity() == 20));

        verify(purchaseOrderRepository)
                .save(any(PurchaseOrder.class));

        verifyNoInteractions(stockMovementService);
    }

    // Test 15: Reject complete order without products
    @Test
    void shouldRejectCompleteOrderWithoutProducts() {

        PurchaseOrderRequest request =
                mock(PurchaseOrderRequest.class);

        when(request.getItems()).thenReturn(List.of());

        assertThrows(
                IllegalArgumentException.class,
                () -> purchaseOrderService.createCompletePurchaseOrder(request)
        );

        verify(purchaseOrderRepository, never())
                .save(any(PurchaseOrder.class));

        verifyNoInteractions(stockMovementService);
    }
}
