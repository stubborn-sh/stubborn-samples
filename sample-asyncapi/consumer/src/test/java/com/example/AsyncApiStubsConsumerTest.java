package com.example;

import java.time.Duration;

import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import sh.stubborn.contract.stubrunner.StubFinder;
import sh.stubborn.contract.stubrunner.StubsMode;
import sh.stubborn.contract.stubrunner.spring.AutoConfigureStubRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Triggers stubs the producer's AsyncAPI document defines ({@code product_created},
 * {@code product_deleted}) and a hand-written one ({@code product_updated}).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@AutoConfigureStubRunner(ids = "com.example:asyncapi-producer:+:stubs", stubsMode = StubsMode.LOCAL)
@EmbeddedKafka(topics = "product.events", bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class AsyncApiStubsConsumerTest {

    @Autowired
    StubFinder stubFinder;

    @Autowired
    ProductCatalog catalog;

    @Test
    void receivesAProductFromTheAsyncApiDocument() {
        stubFinder.trigger("product_created");

        Awaitility.await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            assertThat(catalog.product("SKU-2001")).hasValueSatisfying(product ->
                    assertThat(product).contains("Coffee mug"));
            assertThat(catalog.lastEventType("SKU-2001")).hasValue("PRODUCT_UPSERTED");
        });
    }

    @Test
    void receivesATombstoneFromTheAsyncApiDocument() {
        stubFinder.trigger("product_deleted");

        Awaitility.await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            assertThat(catalog.lastEventType("SKU-2002")).hasValue("PRODUCT_DELETED");
            assertThat(catalog.product("SKU-2002")).isEmpty();
        });
    }

    @Test
    void receivesAProductFromAHandWrittenContract() {
        stubFinder.trigger("product_updated");

        Awaitility.await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertThat(catalog.product("SKU-2003")).hasValueSatisfying(product ->
                        assertThat(product).contains("Espresso cup")));
    }

}
