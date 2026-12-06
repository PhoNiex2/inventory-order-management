
package ie.project.inventoryordermanagement.controller;

import ie.project.inventoryordermanagement.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {

        model.addAttribute(
                "totalProducts",
                dashboardService.getTotalProducts()
        );

        model.addAttribute(
                "totalStockUnits",
                dashboardService.getTotalStockUnits()
        );

        model.addAttribute(
                "lowStockCount",
                dashboardService.getLowStockCount()
        );

        model.addAttribute(
                "outOfStockCount",
                dashboardService.getOutOfStockCount()
        );

        model.addAttribute(
                "recentMovements",
                dashboardService.getRecentMovements()
        );

        return "dashboard";
    }
}
