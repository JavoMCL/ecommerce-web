package com.ecommerce.ecommerce_web.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ServicesController {
    @GetMapping("/services")
    public ServiceResponse services(){
        return new ServiceResponse("TecByte", "available");
    }

    public record ServiceResponse(String service, String status) {}
}
