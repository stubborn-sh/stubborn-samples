package com.example;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Records the ids (record keys) of the orders it receives. */
@Component
public class OrderLog {

    private final List<String> orderIds = new CopyOnWriteArrayList<>();

    @KafkaListener(topics = "order.events")
    public void onOrderEvent(ConsumerRecord<String, String> record) {
        orderIds.add(record.key());
    }

    public List<String> orderIds() {
        return orderIds;
    }

}
