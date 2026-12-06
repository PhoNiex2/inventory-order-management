
package ie.project.inventoryordermanagement.dto;

import ie.project.inventoryordermanagement.entity.MovementType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class StockMovementRequest {

    @NotNull(message = "Please select a product.")
    private Long productId;

    @NotNull(message = "Please select a movement type.")
    private MovementType type;

    @NotNull(message = "Quantity is required.")
    private Integer quantity;

    @Size(max = 255, message = "Reason cannot exceed 255 characters.")
    private String reason;

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public MovementType getType() {
        return type;
    }

    public void setType(MovementType type) {
        this.type = type;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}

