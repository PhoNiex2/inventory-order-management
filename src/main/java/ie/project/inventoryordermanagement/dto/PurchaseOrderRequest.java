
package ie.project.inventoryordermanagement.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;

import java.util.ArrayList;
import java.util.List;

public class PurchaseOrderRequest {

    @NotNull(message = "Please select a supplier.")
    private Long supplierId;

    @Valid
    @NotEmpty(message = "A purchase order must contain at least one product.")
    private List<PurchaseOrderItemRequest> items = new ArrayList<>();

    public PurchaseOrderRequest() {
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public List<PurchaseOrderItemRequest> getItems() {
        return items;
    }

    public void setItems(List<PurchaseOrderItemRequest> items) {
        this.items = items;
    }
}
