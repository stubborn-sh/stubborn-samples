# sample-asyncapi

Kafka messaging contracts kept in an **AsyncAPI 3** document, with
[`stubborn-openapi-validator`](https://github.com/stubborn-sh/stubborn-openapi):

1. **Contracts from the document**: `x-contracts` on the `send` operation and its messages
   become messaging contracts when the Stubborn Contract plugin builds the producer.
2. **Contracts checked against the document**: a hand-written contract next to it is checked
   against the document by `@VerifyContractsAgainstAsyncApi`.

## What it shows

`producer/src/test/resources/contracts/products/asyncapi.yaml` describes the compacted
`product.events` topic: a `ProductRecord` message (an OpenAPI 3.0 `Product` payload, a
`ProductKey` Kafka key with a SKU pattern, an `eventType` header from a message trait) and a
`ProductTombstone` message (`payload: { type: 'null' }`).

```yaml
operations:
  publishProductEvents:
    action: send
    x-contracts:
      - contractId: 1
        label: product_created
        triggeredBy: createProduct()
components:
  messages:
    ProductRecord:
      x-contracts:
        - contractId: 1
          key: SKU-2001          # -> metadata.kafka.outputMessage.key
          headers: { eventType: PRODUCT_UPSERTED }
          body: { sku: SKU-2001, name: Coffee mug }
```

- **Producer** (`./mvnw clean install`):
  - `stubborn-openapi-validator` is a dependency of the `stubborn-contract-maven-plugin`, so the
    plugin turns the document into two contracts: `productCreated` (a record under `SKU-2001`)
    and `productDeleted` (a tombstone for `SKU-2002`, because its message's payload is `null`).
    Their `sentTo` is the channel's `address`.
  - `productUpdated.yml` is written by hand. `ContractsMatchAsyncApiTest` checks it, and the
    converted contracts, against the document before the tests run: the topic, the key (the
    `ProductKey` pattern), the body (the `Product` schema) and the `eventType` header (its enum).
    Try `key: ORDER-2003` to see it fail.
  - The generated tests then check what `ProductEvents` really publishes.
- **Consumer** (`./mvnw clean install`): `AsyncApiStubsConsumerTest` triggers the stubs of both
  kinds of contracts. The stubs jar holds the AsyncAPI document, so the consumer also has
  `stubborn-openapi-validator` on its test classpath: the stub runner converts the document as
  the plugin did.

## Run it

```bash
cd producer && ./mvnw clean install
cd ../consumer && ./mvnw clean install
```

Kafka runs embedded (`@EmbeddedKafka`); no container runtime is needed.

## Notes

- **Java 25**: `stubborn-openapi-validator` is built for Java 25.
- Needs Stubborn Contract **0.2.5** or later (Kafka keys and tombstones) and
  `stubborn-openapi-validator` **0.3.1** or later (AsyncAPI); until they are released the
  sample uses their snapshots. `scripts/set-samples-version.sh` only moves the Stubborn
  Contract version; `stubborn-openapi.version` is set in both poms.
- The document is a single file here. AsyncAPI documents split over many files work too
  (an operation referencing its channel in the root file, `$ref`s between files), but the
  plugin then logs a warning for every split file it tries to read as a YAML contract.
- Maven only.
