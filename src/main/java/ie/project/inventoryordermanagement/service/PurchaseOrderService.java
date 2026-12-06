
package ie.project.inventoryordermanagement.service;

import ie.project.inventoryordermanagement.entity.PurchaseOrder;
import ie.project.inventoryordermanagement.repository.PurchaseOrderRepository;
import ie.project.inventoryordermanagement.exception.ResourceNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.math.BigDecimal;

import ie.project.inventoryordermanagement.entity.Supplier;
import ie.project.inventoryordermanagement.entity.PurchaseOrderStatus;
import ie.project.inventoryordermanagement.repository.SupplierRepository;
import ie.project.inventoryordermanagement.entity.Product;
import ie.project.inventoryordermanagement.entity.PurchaseOrderItem;
import ie.project.inventoryordermanagement.repository.ProductRepository;
import ie.project.inventoryordermanagement.entity.MovementType;
import ie.project.inventoryordermanagement.dto.PurchaseOrderRequest;
import ie.project.inventoryordermanagement.dto.PurchaseOrderItemRequest;

@Service
public class PurchaseOrderService {

    private static final Logger logger =
            LoggerFactory.getLogger(PurchaseOrderService.class);

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final StockMovementService stockMovementService;

    public PurchaseOrderService(
            PurchaseOrderRepository purchaseOrderRepository,
            SupplierRepository supplierRepository,
            ProductRepository productRepository,
            StockMovementService stockMovementService) {

        this.purchaseOrderRepository = purchaseOrderRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.stockMovementService = stockMovementService;
    }

    // Retrieve all purchase orders, newest first
    public List<PurchaseOrder> getAllPurchaseOrders() {

        logger.debug("Retrieving all purchase orders");

        return purchaseOrderRepository
                .findAllByOrderByOrderDateDesc();
    }

    // Retrieve one purchase order by ID with items
    public PurchaseOrder getPurchaseOrderById(Long id) {

        return purchaseOrderRepository.findByIdWithItems(id)
                .orElseThrow(() -> {

                    logger.warn("Purchase order not found. ID: {}", id);

                    return new ResourceNotFoundException(
                            "Purchase order not found with ID: " + id);
                });
    }

    // Create a purchase order
    @Transactional
    public PurchaseOrder createPurchaseOrder(Long supplierId) {

        Supplier supplier = supplierRepository.findById(supplierId)
                .orElseThrow(() -> {

                    logger.warn("Supplier not found. ID: {}", supplierId);

                    return new ResourceNotFoundException(
                            "Supplier not found with ID: " + supplierId);
                });

        PurchaseOrder purchaseOrder = new PurchaseOrder();

        purchaseOrder.setSupplier(supplier);
        purchaseOrder.setStatus(PurchaseOrderStatus.PENDING);

        PurchaseOrder savedOrder =
                purchaseOrderRepository.save(purchaseOrder);

        logger.info(
                "Purchase order created. Order ID: {}, Supplier ID: {}",
                savedOrder.getId(), supplierId);

        return savedOrder;
    }

    // Add a product to a pending purchase order
    @Transactional
    public PurchaseOrder addProductToOrder(
            Long orderId,
            Long productId,
            Integer quantity,
            BigDecimal unitPrice) {

        PurchaseOrder order = getPurchaseOrderById(orderId);

        if (order.getStatus() != PurchaseOrderStatus.PENDING) {

            logger.warn(
                    "Cannot add product to order. Order ID: {}, Status: {}",
                    orderId, order.getStatus());

            throw new IllegalArgumentException(
                    "Products can only be added to pending orders.");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> {

                    logger.warn("Product not found. ID: {}", productId);

                    return new ResourceNotFoundException(
                            "Product not found with ID: " + productId);
                });

        if (quantity == null || quantity <= 0) {

            logger.warn(
                    "Invalid product quantity. Order ID: {}, Product ID: {}",
                    orderId, productId);

            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        if (unitPrice == null ||
                unitPrice.compareTo(BigDecimal.ZERO) <= 0) {

            logger.warn(
                    "Invalid unit price. Order ID: {}, Product ID: {}",
                    orderId, productId);

            throw new IllegalArgumentException(
                    "Unit price must be greater than zero.");
        }

        PurchaseOrderItem item = new PurchaseOrderItem();

        item.setProduct(product);
        item.setQuantity(quantity);
        item.setUnitPrice(unitPrice);

        order.addItem(item);

        PurchaseOrder savedOrder =
                purchaseOrderRepository.save(order);

        logger.info(
                "Product added to purchase order. Order ID: {}, Product ID: {}, Quantity: {}",
                orderId, productId, quantity);

        return savedOrder;
    }

    // Receive a purchase order and update inventory
    @Transactional
    public PurchaseOrder receivePurchaseOrder(Long orderId) {

        PurchaseOrder order = getPurchaseOrderById(orderId);

        // Only pending orders can be received
        if (order.getStatus() != PurchaseOrderStatus.PENDING) {

            logger.warn(
                    "Purchase order receiving rejected. Order ID: {}, Status: {}",
                    orderId, order.getStatus());

            throw new IllegalArgumentException(
                    "Only pending purchase orders can be received.");
        }

        // An order must contain at least one product
        if (order.getItems().isEmpty()) {

            logger.warn(
                    "Cannot receive empty purchase order. Order ID: {}",
                    orderId);

            throw new IllegalArgumentException(
                    "Cannot receive a purchase order with no products.");
        }

        logger.info("Processing purchase order receipt. Order ID: {}",
                orderId);

        // Update inventory for every product in the order
        for (PurchaseOrderItem item : order.getItems()) {

            stockMovementService.recordMovement(
                    item.getProduct().getId(),
                    MovementType.STOCK_IN,
                    item.getQuantity(),
                    "Purchase Order #" + order.getId() + " received"
            );
        }

        // Mark the order as received
        order.setStatus(PurchaseOrderStatus.RECEIVED);

        PurchaseOrder savedOrder =
                purchaseOrderRepository.save(order);

        logger.info(
                "Purchase order marked as received. Order ID: {}, Items: {}",
                orderId, order.getItems().size());

        return savedOrder;
    }

    // Cancel a purchase order
    @Transactional
    public PurchaseOrder cancelPurchaseOrder(Long orderId) {

        PurchaseOrder order = getPurchaseOrderById(orderId);

        // Only pending orders can be cancelled
        if (order.getStatus() != PurchaseOrderStatus.PENDING) {

            logger.warn(
                    "Purchase order cancellation rejected. Order ID: {}, Status: {}",
                    orderId, order.getStatus());

            throw new IllegalArgumentException(
                    "Only pending purchase orders can be cancelled.");
        }

        // Update the order status
        order.setStatus(PurchaseOrderStatus.CANCELLED);

        PurchaseOrder savedOrder =
                purchaseOrderRepository.save(order);

        logger.info("Purchase order marked as cancelled. Order ID: {}",
                orderId);

        return savedOrder;
    }

    // Create a complete purchase order with multiple products
    @Transactional
    public PurchaseOrder createCompletePurchaseOrder(
            PurchaseOrderRequest request) {

        if (request.getItems() == null || request.getItems().isEmpty()) {

            logger.warn("Purchase order creation rejected: no products");

            throw new IllegalArgumentException(
                    "A purchase order must contain at least one product.");
        }

        // Find the selected supplier
        Supplier supplier = supplierRepository
                .findById(request.getSupplierId())
                .orElseThrow(() -> {

                    logger.warn("Supplier not found. ID: {}",
                            request.getSupplierId());

                    return new ResourceNotFoundException(
                            "Supplier not found with ID: "
                                    + request.getSupplierId());
                });

        // Create the purchase order
        PurchaseOrder order = new PurchaseOrder();

        order.setSupplier(supplier);
        order.setStatus(PurchaseOrderStatus.PENDING);

        // Add each product to the order
        for (PurchaseOrderItemRequest itemRequest : request.getItems()) {

            Product product = productRepository
                    .findById(itemRequest.getProductId())
                    .orElseThrow(() -> {

                        logger.warn("Product not found. ID: {}",
                                itemRequest.getProductId());

                        return new ResourceNotFoundException(
                                "Product not found with ID: "
                                        + itemRequest.getProductId());
                    });

            if (itemRequest.getQuantity() == null ||
                    itemRequest.getQuantity() <= 0) {

                logger.warn(
                        "Purchase order creation rejected: invalid quantity. Product ID: {}",
                        itemRequest.getProductId());

                throw new IllegalArgumentException(
                        "Product quantity must be greater than zero.");
            }

            if (itemRequest.getUnitPrice() == null ||
                    itemRequest.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {

                logger.warn(
                        "Purchase order creation rejected: invalid unit price. Product ID: {}",
                        itemRequest.getProductId());

                throw new IllegalArgumentException(
                        "Unit price must be greater than zero.");
            }

            PurchaseOrderItem item = new PurchaseOrderItem();

            item.setProduct(product);
            item.setQuantity(itemRequest.getQuantity());
            item.setUnitPrice(itemRequest.getUnitPrice());

            order.addItem(item);
        }

        // Save the order and all its items together
        PurchaseOrder savedOrder =
                purchaseOrderRepository.save(order);

        logger.info(
                "Complete purchase order created. Order ID: {}, Supplier ID: {}, Items: {}",
                savedOrder.getId(),
                request.getSupplierId(),
                order.getItems().size());

        return savedOrder;
    }
}
