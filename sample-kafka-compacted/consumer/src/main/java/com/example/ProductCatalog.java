package com.example;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * A local copy of the compacted product topic: the latest value per SKU (the record key),
 * with a tombstone (a {@code null} value) removing the product.
 */
@Component
public class ProductCatalog {

    private final Map<String, String> products = new ConcurrentHashMap<>();

    private final Set<String> deleted = ConcurrentHashMap.newKeySet();

    @KafkaListener(topics = "product.events")
    public void onProductEvent(ConsumerRecord<String, String> record) {
        if (record.value() == null) {
            products.remove(record.key());
            deleted.add(record.key());
        }
        else {
            products.put(record.key(), record.value());
            deleted.remove(record.key());
        }
    }

    public Optional<String> product(String sku) {
        return Optional.ofNullable(products.get(sku));
    }

    public boolean wasDeleted(String sku) {
        return deleted.contains(sku);
    }

}
