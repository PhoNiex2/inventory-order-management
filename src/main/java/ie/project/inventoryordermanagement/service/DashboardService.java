
package ie.project.inventoryordermanagement.service;

import ie.project.inventoryordermanagement.repository.ProductRepository;
import org.springframework.stereotype.Service;
import ie.project.inventoryordermanagement.repository.StockMovementRepository;
import ie.project.inventoryordermanagement.entity.StockMovement;
import java.util.List;

@Service
public class DashboardService {

    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;



    public DashboardService(
            ProductRepository productRepository,
            StockMovementRepository stockMovementRepository) {
        this.productRepository = productRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    // Retrieve the five most recent stock movements
    public List<StockMovement> getRecentMovements() {
        return stockMovementRepository
                .findTop5ByOrderByMovementDateDesc();
    }

    // Count all products
    public long getTotalProducts() {
        return productRepository.count();
    }

    // Count products that need restocking
    public long getLowStockCount() {
        return productRepository.findLowStockProducts().size();
    }
    // Calculate the total quantity of all products
    public long getTotalStockUnits() {
        return productRepository.findAll()
                .stream()
                .mapToLong(product -> product.getQuantity())
                .sum();
    }
    // Count products with zero stock
    public long getOutOfStockCount() {
        return productRepository.countByQuantity(0);
    }

}
