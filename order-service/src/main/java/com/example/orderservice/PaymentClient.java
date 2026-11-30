
package com.example.orderservice;

import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class PaymentClient {

    private final PaymentRetryService paymentRetryService;

    public PaymentClient(PaymentRetryService paymentRetryService) {
        this.paymentRetryService = paymentRetryService;
    }

    public String makePayment(long delayMs, int failRate) {

        // Generate one key for this payment request
        String idempotencyKey = UUID.randomUUID().toString();

        // Reuse the same key for all retry attempts
        return paymentRetryService.makePaymentWithRetry(
                delayMs,
                failRate,
                idempotencyKey
        );
    }
}
