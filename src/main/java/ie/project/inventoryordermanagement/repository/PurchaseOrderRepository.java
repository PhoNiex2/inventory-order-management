package ie.project.inventoryordermanagement.repository;

import ie.project.inventoryordermanagement.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

@Repository
public interface PurchaseOrderRepository
        extends JpaRepository<PurchaseOrder, Long> {

    List<PurchaseOrder> findAllByOrderByOrderDateDesc();

    @Query("""
    SELECT DISTINCT po
    FROM PurchaseOrder po
    LEFT JOIN FETCH po.items item
    LEFT JOIN FETCH item.product
    WHERE po.id = :id
    """)
    Optional<PurchaseOrder> findByIdWithItems(@Param("id") Long id);

}
