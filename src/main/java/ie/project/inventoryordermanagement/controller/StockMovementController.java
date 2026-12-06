
package ie.project.inventoryordermanagement.controller;

import ie.project.inventoryordermanagement.dto.StockMovementRequest;
import ie.project.inventoryordermanagement.entity.MovementType;
import ie.project.inventoryordermanagement.repository.ProductRepository;
import ie.project.inventoryordermanagement.service.StockMovementService;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Controller
@RequestMapping("/stock")
public class StockMovementController {

    private final StockMovementService stockMovementService;
    private final ProductRepository productRepository;

    public StockMovementController(
            StockMovementService stockMovementService,
            ProductRepository productRepository) {
        this.stockMovementService = stockMovementService;
        this.productRepository = productRepository;
    }

    // Display all stock movements

    @GetMapping
    public String listMovements(
            @RequestParam(required = false) MovementType type,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,
            @RequestParam(required = false) String search,
            Model model) {

        model.addAttribute(
                "movements",
                stockMovementService.getFilteredMovements(
                        type,
                        productId,
                        fromDate,
                        toDate,
                        search
                )
        );

        // Data for the filter dropdowns
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("movementTypes", MovementType.values());

        // Preserve selected filters after submitting
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedProductId", productId);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("search", search);

        return "stock/list";
    }


    // Display movements for one product
    @GetMapping("/product/{productId}")
    public String listProductMovements(
            @PathVariable Long productId,
            Model model) {

        model.addAttribute(
                "movements",
                stockMovementService.getMovementsByProduct(productId)
        );
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("movementTypes", MovementType.values());
        return "stock/list";
    }

    // Display the stock movement form
    @GetMapping("/new")
    public String showMovementForm(Model model) {
        model.addAttribute("movementRequest", new StockMovementRequest());
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("movementTypes", MovementType.values());

        return "stock/form";
    }

    // Process the submitted stock movement
    @PostMapping
    public String saveMovement(
            @Valid @ModelAttribute("movementRequest")
            StockMovementRequest request,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("products", productRepository.findAll());
            model.addAttribute("movementTypes", MovementType.values());
            return "stock/form";
        }

        try {
            stockMovementService.recordMovement(
                    request.getProductId(),
                    request.getType(),
                    request.getQuantity(),
                    request.getReason()
            );
        } catch (IllegalArgumentException ex) {
            result.reject("stockMovement.invalid", ex.getMessage());
            model.addAttribute("products", productRepository.findAll());
            model.addAttribute("movementTypes", MovementType.values());
            return "stock/form";
        }

        return "redirect:/stock";
    }
}
