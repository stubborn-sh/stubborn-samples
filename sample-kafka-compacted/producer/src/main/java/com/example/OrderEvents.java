package com.example;

import java.util.UUID;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/** Publishes orders keyed by an order id the producer generates. */
@Service
public class OrderEvents {

    static final String TOPIC = "order.events";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OrderEvents(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void create() {
        kafkaTemplate.send(TOPIC, UUID.randomUUID().toString(), new Order("CREATED")).join();
    }

}
