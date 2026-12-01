package com.example;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Publishes the current state of each product to a compacted topic, keyed by SKU: a
 * record when a product is created or changed, a tombstone (the key with a {@code null}
 * value) when it is deleted.
 */
@Service
public class ProductEvents {

    static final String TOPIC = "product.events";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ProductEvents(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(Product product) {
        kafkaTemplate.send(TOPIC, product.sku(), product).join();
    }

    public void delete(String sku) {
        kafkaTemplate.send(TOPIC, sku, null).join();
    }

    /** A new SKU is a new key: a tombstone for the old key and a record for the new one. */
    public void rename(String oldSku, Product renamed) {
        delete(oldSku);
        publish(renamed);
    }

}
