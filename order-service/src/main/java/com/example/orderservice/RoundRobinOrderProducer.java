package com.example.orderservice;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class RoundRobinOrderProducer {

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public RoundRobinOrderProducer(
            KafkaTemplate<String, OrderEvent> roundRobinKafkaTemplate) {
        this.kafkaTemplate = roundRobinKafkaTemplate;
    }

    public void sendOrderWithoutKey(String customerId, String status, int seq) {

        OrderEvent event = new OrderEvent(customerId, status, seq);

        kafkaTemplate.send("orders", null, event);

        System.out.println("ROUND ROBIN SENT: customer=" + customerId
                + ", status=" + status
                + ", seq=" + seq);
    }
}