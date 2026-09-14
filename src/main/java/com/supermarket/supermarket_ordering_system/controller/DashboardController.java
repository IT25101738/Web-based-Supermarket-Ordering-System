package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

@Controller
@RequestMapping("/management")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        return "redirect:/management-dashboard.html";
    }

    @GetMapping("/api/metrics")
    @ResponseBody
    public Map<String, Object> getMetricsApi() {
        return dashboardService.getDashboardMetrics();
    }
}
