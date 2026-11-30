
package com.example.paymentservice;

import org.springframework.web.bind.annotation.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class PaymentController {

    private final Map<String, String> processedPayments =
            new ConcurrentHashMap<>();

    @PostMapping("/pay")
    public String pay(
            @RequestParam(defaultValue = "0") long delayMs,
            @RequestParam(defaultValue = "0") int failRate,
            @RequestHeader("Idempotency-Key") String idempotencyKey) {

        // Return previous result if this payment was already processed
        if (processedPayments.containsKey(idempotencyKey)) {
            System.out.println("DUPLICATE PAYMENT IGNORED: " + idempotencyKey);
            return processedPayments.get(idempotencyKey);

        }

        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Payment interrupted");
        }
        if (failRate < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid fail rate"
            );
        }
        if (Math.random() * 100 < failRate) {
            throw new RuntimeException("Payment failed!");
        }

        String result = "Payment successful!";

        processedPayments.put(idempotencyKey, result);

        System.out.println("PAYMENT PROCESSED: " + idempotencyKey);

        return result;
    }
}
