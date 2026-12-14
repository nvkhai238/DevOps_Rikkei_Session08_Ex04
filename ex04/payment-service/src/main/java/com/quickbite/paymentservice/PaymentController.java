package com.quickbite.paymentservice;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PaymentController {

    @GetMapping("/api/payment/ping")
    public Map<String, String> ping() {
        return Map.of("service", "payment-service", "status", "UP");
    }
}
