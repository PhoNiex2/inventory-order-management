package ie.project.inventoryordermanagement.controller;

import ie.project.inventoryordermanagement.service.DashboardService;
import jakarta.servlet.http.HttpServletRequest;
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
    public String showDashboard(
            Model model,
            HttpServletRequest request) {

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

        // Check whether the logged-in user is an admin
        model.addAttribute(
                "isAdmin",
                request.isUserInRole("ADMIN")
        );

        return "dashboard";
    }
}