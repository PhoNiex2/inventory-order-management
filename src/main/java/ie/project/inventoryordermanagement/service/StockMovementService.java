
package ie.project.inventoryordermanagement.service;

import ie.project.inventoryordermanagement.entity.MovementType;
import ie.project.inventoryordermanagement.entity.Product;
import ie.project.inventoryordermanagement.entity.StockMovement;
import ie.project.inventoryordermanagement.exception.ResourceNotFoundException;
import ie.project.inventoryordermanagement.repository.ProductRepository;
import ie.project.inventoryordermanagement.repository.StockMovementRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Locale;

@Service
public class StockMovementService {

    private static final Logger logger =
            LoggerFactory.getLogger(StockMovementService.class);

    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;

    public StockMovementService(
            StockMovementRepository stockMovementRepository,
            ProductRepository productRepository) {

        this.stockMovementRepository = stockMovementRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public StockMovement recordMovement(
            Long productId,
            MovementType type,
            Integer quantity,
            String reason) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> {

                    logger.warn("Product not found. ID: {}", productId);

                    return new ResourceNotFoundException(
                            "Product not found with ID: " + productId);
                });

        if (type == null) {

            logger.warn("Stock movement rejected: missing movement type. Product ID: {}",
                    productId);

            throw new IllegalArgumentException(
                    "Movement type is required.");
        }

        if (quantity == null || quantity == 0) {

            logger.warn("Stock movement rejected: invalid quantity. Product ID: {}",
                    productId);

            throw new IllegalArgumentException(
                    "Quantity must not be zero.");
        }

        // Record stock before the movement
        int currentQuantity = product.getQuantity();

        int newQuantity;

        switch (type) {

            case STOCK_IN:

                if (quantity < 0) {

                    logger.warn("Stock In rejected: negative quantity. Product ID: {}",
                            productId);

                    throw new IllegalArgumentException(
                            "Stock In quantity must be positive.");
                }

                newQuantity = Math.addExact(currentQuantity, quantity);
                break;

            case STOCK_OUT:

                if (quantity < 0) {

                    logger.warn("Stock Out rejected: negative quantity. Product ID: {}",
                            productId);

                    throw new IllegalArgumentException(
                            "Stock Out quantity must be positive.");
                }

                if (quantity > currentQuantity) {

                    logger.warn(
                            "Insufficient stock. Product ID: {}, Available: {}, Requested: {}",
                            productId, currentQuantity, quantity);

                    throw new IllegalArgumentException(
                            "Insufficient stock available.");
                }

                newQuantity = currentQuantity - quantity;
                break;

            case ADJUSTMENT:

                newQuantity = Math.addExact(currentQuantity, quantity);

                if (newQuantity < 0) {

                    logger.warn(
                            "Stock adjustment rejected. Product ID: {}, Current stock: {}, Adjustment: {}",
                            productId, currentQuantity, quantity);

                    throw new IllegalArgumentException(
                            "Stock adjustment cannot result in negative stock.");
                }

                break;

            default:

                logger.warn("Invalid movement type. Product ID: {}", productId);

                throw new IllegalArgumentException(
                        "Invalid movement type.");
        }

        // Update product inventory
        product.setQuantity(newQuantity);
        productRepository.save(product);

        // Record the movement history
        StockMovement movement = new StockMovement();

        movement.setProduct(product);
        movement.setType(type);
        movement.setQuantity(quantity);
        movement.setReason(reason);

        // Save before and after quantities
        movement.setQuantityBefore(currentQuantity);
        movement.setQuantityAfter(newQuantity);

        StockMovement savedMovement =
                stockMovementRepository.save(movement);

        logger.info(
                "Stock movement recorded: Type={}, Product ID={}, Quantity={}, Before={}, After={}",
                type, productId, quantity, currentQuantity, newQuantity);

        return savedMovement;
    }

    public List<StockMovement> getAllMovements() {

        logger.debug("Retrieving all stock movements");

        return stockMovementRepository
                .findAllByOrderByMovementDateDesc();
    }

    public List<StockMovement> getMovementsByProduct(Long productId) {

        if (!productRepository.existsById(productId)) {

            logger.warn("Stock history requested for nonexistent product. ID: {}",
                    productId);

            throw new ResourceNotFoundException(
                    "Product not found with ID: " + productId);
        }

        return stockMovementRepository
                .findByProduct_IdOrderByMovementDateDesc(productId);
    }

    public List<StockMovement> getFilteredMovements(
            MovementType type,
            Long productId,
            LocalDate fromDate,
            LocalDate toDate,
            String search) {

        logger.debug("Retrieving filtered stock movements");

        List<Specification<StockMovement>> filters = new ArrayList<>();

        // Filter by movement type
        if (type != null) {
            filters.add((root, query, cb) ->
                    cb.equal(root.get("type"), type));
        }

        // Filter by product
        if (productId != null) {
            filters.add((root, query, cb) ->
                    cb.equal(root.get("product").get("id"), productId));
        }

        // From date (inclusive)
        if (fromDate != null) {

            LocalDateTime start = fromDate.atStartOfDay();

            filters.add((root, query, cb) ->
                    cb.greaterThanOrEqualTo(
                            root.get("movementDate"), start));
        }

        // To date (inclusive)
        if (toDate != null) {

            LocalDateTime end = toDate.plusDays(1).atStartOfDay();

            filters.add((root, query, cb) ->
                    cb.lessThan(root.get("movementDate"), end));
        }

        // Search product name or movement reason
        if (search != null && !search.isBlank()) {

            String keyword = "%" +
                    search.trim().toLowerCase(Locale.ROOT) + "%";

            filters.add((root, query, cb) ->
                    cb.or(
                            cb.like(
                                    cb.lower(root.get("product").get("name")),
                                    keyword),
                            cb.like(
                                    cb.lower(root.get("reason")),
                                    keyword)
                    ));
        }

        Specification<StockMovement> specification =
                Specification.allOf(filters);

        return stockMovementRepository.findAll(
                specification,
                Sort.by(Sort.Direction.DESC, "movementDate")
        );
    }
}
