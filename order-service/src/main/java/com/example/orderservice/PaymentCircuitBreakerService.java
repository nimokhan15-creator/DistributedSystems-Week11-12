package com.example.orderservice;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;

@Service
public class PaymentCircuitBreakerService {

    private final PaymentRetryService paymentRetryService;

    public PaymentCircuitBreakerService(
            PaymentRetryService paymentRetryService) {
        this.paymentRetryService = paymentRetryService;
    }

    @CircuitBreaker(
            name = "paymentCircuitBreaker",
            fallbackMethod = "paymentFallback"
    )
    public String makePayment(
            long delayMs, int failRate, String idempotencyKey) {

        System.out.println("CIRCUIT BREAKER: Calling payment service...");

        return paymentRetryService.makePaymentWithRetry(
                delayMs,
                failRate,
                idempotencyKey
        );
    }

    public String paymentFallback(
            long delayMs,
            int failRate,
            String idempotencyKey,
            Exception e) {

        System.out.println("CIRCUIT BREAKER FALLBACK: " + e.getMessage());

        return "Payment service unavailable - circuit breaker activated";
    }
}