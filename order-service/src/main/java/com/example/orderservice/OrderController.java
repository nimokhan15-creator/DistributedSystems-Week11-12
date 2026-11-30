
package com.example.orderservice;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/orders")
public class OrderController {
    @PostMapping("/send-one")
    public String sendOneOrder() {

        orderProducer.sendOrder("CRASH-TEST", "CREATED", 1);

        return "One crash-test event sent!";
    }
    private final OrderProducer orderProducer;
    private final RoundRobinOrderProducer roundRobinOrderProducer;

    public OrderController(
            OrderProducer orderProducer,
            RoundRobinOrderProducer roundRobinOrderProducer) {

        this.orderProducer = orderProducer;
        this.roundRobinOrderProducer = roundRobinOrderProducer;
    }

    @PostMapping("/send")
    public String sendOrders() {

        String[] customers = {
                "CUST-01", "CUST-02", "CUST-03", "CUST-04", "CUST-05",
                "CUST-06", "CUST-07", "CUST-08", "CUST-09", "CUST-10"
        };

        for (String customerId : customers) {
            orderProducer.sendOrder(customerId, "CREATED", 1);
            orderProducer.sendOrder(customerId, "PAID", 2);
            orderProducer.sendOrder(customerId, "SHIPPED", 3);
        }

        return "Successfully sent 30 order events!";
    }

    @PostMapping("/send-round-robin")
    public String sendOrdersRoundRobin() {

        String[] customers = {
                "CUST-01", "CUST-02", "CUST-03", "CUST-04", "CUST-05",
                "CUST-06", "CUST-07", "CUST-08", "CUST-09", "CUST-10"
        };

        for (String customerId : customers) {
            roundRobinOrderProducer.sendOrderWithoutKey(customerId, "CREATED", 1);
            roundRobinOrderProducer.sendOrderWithoutKey(customerId, "PAID", 2);
            roundRobinOrderProducer.sendOrderWithoutKey(customerId, "SHIPPED", 3);
        }

        return "Successfully sent 30 round-robin events!";
    }
}
