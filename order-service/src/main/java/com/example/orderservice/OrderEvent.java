
package com.example.orderservice;

public record OrderEvent(
        String customerId,
        String status,
        int seq
) {}
