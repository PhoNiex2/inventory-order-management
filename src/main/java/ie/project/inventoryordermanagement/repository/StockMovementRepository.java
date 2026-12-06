
package ie.project.inventoryordermanagement.repository;

import ie.project.inventoryordermanagement.entity.StockMovement;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockMovementRepository
        extends JpaRepository<StockMovement, Long>,
        JpaSpecificationExecutor<StockMovement> {

    // All stock movements, newest first
    List<StockMovement> findAllByOrderByMovementDateDesc();

    // Movements for a specific product
    List<StockMovement> findByProduct_IdOrderByMovementDateDesc(
            Long productId
    );

    // Latest five movements for dashboard
    List<StockMovement> findTop5ByOrderByMovementDateDesc();
}
