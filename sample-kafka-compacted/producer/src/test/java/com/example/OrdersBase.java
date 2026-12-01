package com.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import sh.stubborn.contract.verifier.messaging.boot.AutoConfigureMessageVerifier;

@SpringBootTest
@AutoConfigureMessageVerifier
@EmbeddedKafka(topics = { "product.events", "order.events" },
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
public abstract class OrdersBase {

    @Autowired
    OrderEvents orderEvents;

    public void createOrder() {
        orderEvents.create();
    }

}
