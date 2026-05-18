package com.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * FIX: Was redirecting "/" to "/api/products" (returns JSON).
 *      Now serves index.html (the login page) from static resources.
 *      Spring Boot automatically serves static/index.html at "/",
 *      so this controller just ensures that mapping is explicit.
 */
@Controller
public class RootController {

    @GetMapping("/")
    public String index() {
        return "forward:/index.html";
    }
}