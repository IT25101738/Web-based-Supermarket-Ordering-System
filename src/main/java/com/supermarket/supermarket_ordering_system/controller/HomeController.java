package com.supermarket.supermarket_ordering_system.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        // Returns the index.html template from the templates folder
        return "index";
    }
}