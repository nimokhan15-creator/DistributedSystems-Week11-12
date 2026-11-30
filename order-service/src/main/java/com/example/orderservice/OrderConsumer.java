
package com.example.orderservice;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class OrderConsumer {

    private final OrderEventRepository repository;

    @Value("${app.crash-after-save:false}")
    private boolean crashAfterSave;

    private final AtomicBoolean crashed = new AtomicBoolean(false);

    public OrderConsumer(OrderEventRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(
            topics = "orders",
            groupId = "order-group",
            concurrency = "3"
    )
    public void consume(
            ConsumerRecord<String, OrderEvent> record,
            Acknowledgment acknowledgment) {

        OrderEvent event = record.value();

        // Save event to PostgreSQL first
        boolean saved = repository.saveIfNotProcessed(event);

        if (saved) {
            System.out.println(
                    "SAVED: customer=" + event.customerId()
                            + ", status=" + event.status()
                            + ", seq=" + event.seq()
            );
        }
        // Simulate crash after saving but before acknowledgment
        if (crashAfterSave && crashed.compareAndSet(false, true)) {
            System.out.println("SIMULATING CRASH BEFORE ACKNOWLEDGMENT!");
            Runtime.getRuntime().halt(1);
        }

        // Acknowledge only after successful database save
        acknowledgment.acknowledge();

        System.out.println(
                "ACKNOWLEDGED: customer=" + event.customerId()
                        + ", seq=" + event.seq()
        );
    }
}
