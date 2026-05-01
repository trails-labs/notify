package com.money.trails.notify.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.common.serialization.Deserializer;

public class KafkaJsonDeserializer implements Deserializer<JsonNode> {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public JsonNode deserialize(String topic, byte[] data) {
        if (data == null) return null;
        try {
            return objectMapper.readValue(data, JsonNode.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize Kafka message", e);
        }
    }
}
