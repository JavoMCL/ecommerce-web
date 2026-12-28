package com.ecommerce.ecommerce_web.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminController {

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public AdminResponse admin() {
        return new AdminResponse("admin");
    }

    public record AdminResponse(String area) {}
}
