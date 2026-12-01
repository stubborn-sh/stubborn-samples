package com.example;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * A local copy of the compacted product topic: the latest value per SKU (the record key),
 * with a tombstone (a {@code null} value) removing the product. Remembers the last
 * {@code eventType} header per SKU.
 */
@Component
public class ProductCatalog {

    private final Map<String, String> products = new ConcurrentHashMap<>();

    private final Map<String, String> lastEventTypes = new ConcurrentHashMap<>();

    @KafkaListener(topics = "product.events")
    public void onProductEvent(ConsumerRecord<String, String> record) {
        Header eventType = record.headers().lastHeader("eventType");
        if (eventType != null) {
            lastEventTypes.put(record.key(), new String(eventType.value(), StandardCharsets.UTF_8));
        }
        if (record.value() == null) {
            products.remove(record.key());
        }
        else {
            products.put(record.key(), record.value());
        }
    }

    public Optional<String> product(String sku) {
        return Optional.ofNullable(products.get(sku));
    }

    public Optional<String> lastEventType(String sku) {
        return Optional.ofNullable(lastEventTypes.get(sku));
    }

}
