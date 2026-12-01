package com.example;

import org.junit.jupiter.api.Test;
import sh.stubborn.contract.openapi.validation.VerifyContractsAgainstAsyncApi;

/**
 * Checks every messaging contract (the ones converted from the document and the
 * hand-written ones) against the AsyncAPI document before the tests run: the topic, the
 * Kafka key, the payload and the headers must match one of the messages the document
 * says the producer sends.
 */
@VerifyContractsAgainstAsyncApi(asyncApiDocument = "src/test/resources/contracts/products/asyncapi.yaml",
        contractsDir = "src/test/resources/contracts")
class ContractsMatchAsyncApiTest {

    @Test
    void contractsMatchTheAsyncApiDocument() {
        // the check runs before this test; it fails the class if a contract does not match
    }

}
