package com.example;

import java.nio.charset.StandardCharsets;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Publishes the current state of each product to the compacted {@code product.events}
 * topic described in {@code asyncapi.yaml}: a record keyed by SKU, or a tombstone when a
 * product is deleted, each with an {@code eventType} header.
 */
@Service
public class ProductEvents {

    static final String TOPIC = "product.events";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ProductEvents(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(Product product) {
        send(product.sku(), product, "PRODUCT_UPSERTED");
    }

    public void delete(String sku) {
        send(sku, null, "PRODUCT_DELETED");
    }

    private void send(String sku, Object value, String eventType) {
        ProducerRecord<String, Object> record = new ProducerRecord<>(TOPIC, sku, value);
        record.headers().add("eventType", eventType.getBytes(StandardCharsets.UTF_8));
        kafkaTemplate.send(record).join();
    }

}
