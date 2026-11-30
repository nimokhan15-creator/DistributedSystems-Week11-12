
package com.example.orderservice;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderProducer {

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;


    public OrderProducer(KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendOrder(String customerId, String status, int seq) {

        OrderEvent event = new OrderEvent(customerId, status, seq);

        kafkaTemplate.send("orders", customerId, event);

        System.out.println("SENT: customer=" + customerId
                + ", status=" + status
                + ", seq=" + seq);
    }
}
