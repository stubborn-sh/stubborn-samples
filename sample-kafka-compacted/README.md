# sample-kafka-compacted

Messaging contracts for a **compacted Kafka topic**: record keys, tombstones, and one
trigger that publishes several records. Everything Kafka-specific is in the contract's
`metadata.kafka.outputMessage` section; the rest of the contract is the usual messaging
contract.

## What it shows

The producer keeps the current state of each product on `product.events`, keyed by SKU,
and publishes orders on `order.events`, keyed by a generated order id.

| Contract (`producer/src/test/resources/contracts`) | Kafka metadata | What it checks |
|---|---|---|
| `products/productCreated.yml` | `key: SKU-1001` | the record is published under the SKU |
| `products/productDeleted.yml` | `key: SKU-1002`, `tombstone: true`, no body | deleting publishes the key with a `null` value |
| `products/productRenamedOldKeyDeleted.yml` | `key: SKU-1003`, `tombstone: true` | renaming publishes a tombstone for the old SKU... |
| `products/productRenamedNewKeyPublished.yml` | `key: SKU-1004` | ...and a record for the new SKU, from the same `triggeredBy` |
| `orders/orderCreated.yml` | `key` + `keyMatcher: { predefined: uuid }` | the producer may use any UUID; the stub uses the given one |

```yaml
outputMessage:
  sentTo: product.events
metadata:
  kafka:
    outputMessage:
      key: SKU-1002
      tombstone: true
```

- **Producer** (`./mvnw clean install`): the generated test of each contract only checks the
  record it describes: a record with another key, or a `null` value where a record is
  expected (and the other way round), is skipped. So two contracts can share
  `renameProduct()`, which publishes two records.
- **Consumer** (`./mvnw clean install`): `CompactedTopicConsumerTest` triggers each stub. The
  stub runner publishes it under the contract's key, and a tombstone with a `null` value, so
  `ProductCatalog` (a local copy of the compacted topic) stores, removes and moves products by
  SKU, and `OrderLog` sees the stub's order id.

## Run it

```bash
cd producer && ./mvnw clean install
cd ../consumer && ./mvnw clean install
```

Kafka runs embedded (`@EmbeddedKafka`); no container runtime is needed.

## Notes

- Needs Stubborn Contract **0.2.5** or later (Kafka keys and tombstones); until it is released
  the sample uses `0.2.5-SNAPSHOT`.
- The generated tests read `product.events` from the beginning, and all contracts share one
  embedded broker. Each scenario therefore uses its own SKU, so a record left by one test
  cannot satisfy another.
- Maven only.
