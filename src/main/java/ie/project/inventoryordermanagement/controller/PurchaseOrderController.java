
package ie.project.inventoryordermanagement.controller;

import ie.project.inventoryordermanagement.service.PurchaseOrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import ie.project.inventoryordermanagement.dto.PurchaseOrderRequest;
import ie.project.inventoryordermanagement.dto.PurchaseOrderItemRequest;
import ie.project.inventoryordermanagement.repository.SupplierRepository;
import ie.project.inventoryordermanagement.repository.ProductRepository;

import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequestMapping("/purchase-orders")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    public PurchaseOrderController(
            PurchaseOrderService purchaseOrderService,
            SupplierRepository supplierRepository,
            ProductRepository productRepository) {

        this.purchaseOrderService = purchaseOrderService;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
    }


    //cancel the purchase order
    @PostMapping("/{id}/cancel")
    public String cancelPurchaseOrder(@PathVariable Long id) {

        purchaseOrderService.cancelPurchaseOrder(id);

        return "redirect:/purchase-orders/" + id;
    }


    //
    @GetMapping("/new")
    public String showCreateOrderForm(Model model) {

        PurchaseOrderRequest request = new PurchaseOrderRequest();

        // Start the form with one empty product row
        request.getItems().add(new PurchaseOrderItemRequest());

        model.addAttribute("purchaseOrderRequest", request);
        model.addAttribute("suppliers", supplierRepository.findAll());
        model.addAttribute("products", productRepository.findAll());

        return "purchase-orders/form";
    }


    // Display all purchase orders
    @GetMapping
    public String listPurchaseOrders(Model model) {

        model.addAttribute(
                "orders",
                purchaseOrderService.getAllPurchaseOrders()
        );

        return "purchase-orders/list";
    }

    // Display details of a specific purchase order
    @GetMapping("/{id}")
    public String viewPurchaseOrder(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
                "order",
                purchaseOrderService.getPurchaseOrderById(id)
        );

        return "purchase-orders/details";
    }


    //What happens when the form is submitted?
    //1. Spring converts the form inputs into a PurchaseOrderRequest.
    //2. @Valid checks the supplier, products, quantities and prices.
    //3. If validation fails, the form displays errors without saving anything.
    //4. If validation passes, the service creates the purchase order and its items in MySQL.
    //5. The browser redirects to /purchase-orders.
    @PostMapping
    public String createPurchaseOrder(
            @Valid @ModelAttribute("purchaseOrderRequest")
            PurchaseOrderRequest request,
            BindingResult result,
            Model model) {

        // Check form validation
        if (result.hasErrors()) {
            model.addAttribute("suppliers", supplierRepository.findAll());
            model.addAttribute("products", productRepository.findAll());
            return "purchase-orders/form";
        }

        try {
            // Save the order and its products
            purchaseOrderService.createCompletePurchaseOrder(request);

        } catch (IllegalArgumentException ex) {

            // Display business validation errors
            result.reject("purchaseOrder.invalid", ex.getMessage());

            model.addAttribute("suppliers", supplierRepository.findAll());
            model.addAttribute("products", productRepository.findAll());

            return "purchase-orders/form";
        }

        // Return to purchase order list after successful creation
        return "redirect:/purchase-orders";
    }

    //When a user clicks Receive Order  Spring Boot will:
    //1. Find the purchase order.
    //2. Check that its status is PENDING.
    //3. Add the ordered quantities to product inventory.
    //4. Record a STOCK_IN movement.
    //5. Change the order status to RECEIVED.
    @PostMapping("/{id}/receive")
    public String receivePurchaseOrder(@PathVariable Long id) {

        purchaseOrderService.receivePurchaseOrder(id);

        return "redirect:/purchase-orders/" + id;
    }


}
