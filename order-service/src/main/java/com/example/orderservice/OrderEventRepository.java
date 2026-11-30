
package com.example.orderservice;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class OrderEventRepository {

    private final JdbcTemplate jdbcTemplate;

    public OrderEventRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public boolean saveIfNotProcessed(OrderEvent event) {

        // Create a stable ID for this customer event
        String eventId = event.customerId() + "-" + event.seq();

        // Try to register the event ID
        int inserted = jdbcTemplate.update(
                "INSERT INTO processed_event (event_id) VALUES (?) ON CONFLICT DO NOTHING",
                eventId
        );

        // If the event already exists, do not save it again
        if (inserted == 0) {
            System.out.println("DUPLICATE IGNORED: " + eventId);
            return false;
        }

        // Save the event only if its ID is new
        jdbcTemplate.update(
                "INSERT INTO order_events (customer_id, status, seq) VALUES (?, ?, ?)",
                event.customerId(),
                event.status(),
                event.seq()
        );

        return true;
    }
}
