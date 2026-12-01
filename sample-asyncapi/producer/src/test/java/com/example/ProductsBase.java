package com.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import sh.stubborn.contract.verifier.messaging.boot.AutoConfigureMessageVerifier;

@SpringBootTest
@AutoConfigureMessageVerifier
@EmbeddedKafka(topics = "product.events", bootstrapServersProperty = "spring.kafka.bootstrap-servers")
public abstract class ProductsBase {

    @Autowired
    ProductEvents productEvents;

    // contracts generated from asyncapi.yaml

    public void createProduct() {
        productEvents.publish(new Product("SKU-2001", "Coffee mug"));
    }

    public void deleteProduct() {
        productEvents.delete("SKU-2002");
    }

    // the hand-written productRenamed.yml, checked against asyncapi.yaml

    public void updateProduct() {
        productEvents.publish(new Product("SKU-2003", "Espresso cup"));
    }

}
