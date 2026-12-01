package com.example;

import java.time.Duration;

import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import sh.stubborn.contract.stubrunner.StubFinder;
import sh.stubborn.contract.stubrunner.spring.AutoConfigureStubRunner;
import sh.stubborn.contract.stubrunner.StubsMode;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Triggers the producer's stubs: each is published under the key from its contract's
 * {@code metadata.kafka.outputMessage}, and a tombstone contract is published with a
 * {@code null} value.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@AutoConfigureStubRunner(ids = "com.example:kafka-compacted-producer:+:stubs", stubsMode = StubsMode.LOCAL)
@EmbeddedKafka(topics = { "product.events", "order.events" },
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class CompactedTopicConsumerTest {

    @Autowired
    StubFinder stubFinder;

    @Autowired
    ProductCatalog catalog;

    @Autowired
    OrderLog orders;

    @Test
    void storesAProductUnderItsSku() {
        stubFinder.trigger("product_created");

        Awaitility.await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertThat(catalog.product("SKU-1001")).hasValueSatisfying(product ->
                        assertThat(product).contains("Coffee mug")));
    }

    @Test
    void removesAProductOnItsTombstone() {
        stubFinder.trigger("product_deleted");

        Awaitility.await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            assertThat(catalog.wasDeleted("SKU-1002")).isTrue();
            assertThat(catalog.product("SKU-1002")).isEmpty();
        });
    }

    @Test
    void movesARenamedProductToItsNewSku() {
        stubFinder.trigger("product_renamed_old_key_deleted");
        stubFinder.trigger("product_renamed_new_key_published");

        Awaitility.await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            assertThat(catalog.wasDeleted("SKU-1003")).isTrue();
            assertThat(catalog.product("SKU-1004")).hasValueSatisfying(product ->
                    assertThat(product).contains("Tea cup"));
        });
    }

    @Test
    void receivesAnOrderUnderTheStubsOrderId() {
        stubFinder.trigger("order_created");

        Awaitility.await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertThat(orders.orderIds()).contains("3f2b6c1e-8d4a-4f7b-9c2e-1a5d6e7f8a9b"));
    }

}
