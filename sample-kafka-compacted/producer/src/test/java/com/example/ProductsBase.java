package com.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import sh.stubborn.contract.verifier.messaging.boot.AutoConfigureMessageVerifier;

@SpringBootTest
@AutoConfigureMessageVerifier
@EmbeddedKafka(topics = { "product.events", "order.events" },
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
public abstract class ProductsBase {

    @Autowired
    ProductEvents productEvents;

    public void createProduct() {
        productEvents.publish(new Product("SKU-1001", "Coffee mug"));
    }

    public void deleteProduct() {
        productEvents.delete("SKU-1002");
    }

    public void renameProduct() {
        productEvents.rename("SKU-1003", new Product("SKU-1004", "Tea cup"));
    }

}
