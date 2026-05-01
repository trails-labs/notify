package com.money.trails.notify.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.money.trails.notify.config.KafkaConsumerConfig;
import com.money.trails.notify.kafka.KafkaJsonDeserializer;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class RawKafkaNotificationConsumer {

    private final KafkaConsumer<String, JsonNode> consumer;

    public RawKafkaNotificationConsumer(KafkaConsumerConfig config) {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, config.getBootstrapServer());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, config.getConsumerGroup());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, KafkaJsonDeserializer.class);
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, config.getAutoOffsetReset());
        props.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 5);
        this.consumer = new KafkaConsumer<>(props);
        this.consumer.subscribe(List.of(config.getTopic()));
    }

    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void pollLoop() {
        log.info("Raw Kafka consumer started");
        try {
            while (!Thread.currentThread().isInterrupted()) {
                ConsumerRecords<String, JsonNode> records = consumer.poll(Duration.ofMillis(100));
                for (ConsumerRecord<String, JsonNode> record : records) {
                    log.info("Consumed events={}", records.count());
                    log.info("topic={} partition={} offset={} key={} value={}",
                            record.topic(), record.partition(), record.offset(),
                            record.key(), record.value());
                    processRecord(record);
                }

                if (!records.isEmpty()) {
                    consumer.commitSync();
                    log.info("Committed offset for {} records", records.count());
                }
            }
        } catch (WakeupException ex) {
            log.info("Raw Kafka consumer shutting down");
        } catch (Exception ex) {
            log.error("Error in raw kafka poll loop", ex);
        } finally {
            consumer.close();
            log.info("Raw Kafka consumer closed");
        }
    }

    private void processRecord(ConsumerRecord<String, JsonNode> record) {
        JsonNode event = record.value();
        log.info("Processing event type={} at partition={} offset={}",
                event.get("type").asText(), record.partition(), record.offset());
    }

    @PreDestroy
    public void shutdown() {
        consumer.wakeup();
    }
}
