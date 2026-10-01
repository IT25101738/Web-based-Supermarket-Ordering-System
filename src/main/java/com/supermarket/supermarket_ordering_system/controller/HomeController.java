package com.supermarket.supermarket_ordering_system.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(HttpSession session) {
        if (session != null) {
            session.setAttribute("userId", 1);
            session.setAttribute("customerId", 1L);
            session.setAttribute("user", "Test Customer");
            session.setAttribute("customerName", "Test Customer");
            session.setAttribute("customerEmail", "customer@smartmart.lk");
            session.setAttribute("shippingAddress", "No. 42, Galle Road, Colombo 03");
            session.setAttribute("phone", "0771234567");
        }
        return "forward:/index.html";
    }

    @GetMapping("/cart")
    public String cart() {
        return "forward:/cart.html";
    }

    @GetMapping("/checkout")
    public String checkout() {
        return "forward:/checkout.html";
    }

    @GetMapping("/orders")
    public String orders(jakarta.servlet.http.HttpServletRequest request) {
        String action = request.getParameter("action");
        if ("track".equalsIgnoreCase(action)) {
            return "forward:/order-track.html";
        }
        return "forward:/order-history.html";
    }

    @GetMapping("/orders/track")
    public String trackOrder() {
        return "forward:/order-track.html";
    }
}