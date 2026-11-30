package com.example.orderservice;

import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class PaymentRetryService {

    private final RestTemplate restTemplate;

    public PaymentRetryService() {
        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(1000);
        factory.setReadTimeout(2000);

        this.restTemplate = new RestTemplate(factory);
    }

    @Retry(name = "paymentRetry", fallbackMethod = "paymentFallback")
    public String makePaymentWithRetry(
            long delayMs, int failRate, String idempotencyKey) {

        System.out.println("ATTEMPT: Calling payment service...");

        String url = "http://localhost:8081/pay?delayMs="
                + delayMs + "&failRate=" + failRate;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Idempotency-Key", idempotencyKey);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        return restTemplate.postForObject(url, request, String.class);
    }

    public String paymentFallback(
            long delayMs,
            int failRate,
            String idempotencyKey,
            Exception e) {

        System.out.println("All payment retry attempts failed.");

        throw new RuntimeException("Payment failed after retries", e);

    }
}