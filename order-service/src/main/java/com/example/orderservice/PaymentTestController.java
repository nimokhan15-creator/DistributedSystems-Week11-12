package com.example.orderservice;

import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/payment")
public class PaymentTestController {

    private final PaymentCircuitBreakerService circuitBreakerService;

    public PaymentTestController(
            PaymentCircuitBreakerService circuitBreakerService) {
        this.circuitBreakerService = circuitBreakerService;
    }

    @PostMapping("/test")
    public String testPayment(
            @RequestParam(defaultValue = "0") long delayMs,
            @RequestParam(defaultValue = "0") int failRate) {

        String idempotencyKey = UUID.randomUUID().toString();

        return circuitBreakerService.makePayment(
                delayMs,
                failRate,
                idempotencyKey
        );
    }
}