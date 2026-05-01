//package com.money.trails.notify.consumer;
//
//import com.fasterxml.jackson.databind.JsonNode;
//import com.money.trails.notify.constants.AuditLogStatus;
//import com.money.trails.notify.model.AuditLog;
//import com.money.trails.notify.service.AuditLogService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.kafka.annotation.KafkaListener;
//import org.springframework.stereotype.Service;
//
//import java.util.concurrent.CompletableFuture;
//
//@Service
//@Slf4j
//@RequiredArgsConstructor
//public class NotificationEventListener {
//
//    private final AuditLogService auditLogService;
//
//    @KafkaListener(
//            topics = "#{kafkaConsumerConfig.topic}",
//            groupId = "#{kafkaConsumerConfig.consumerGroup}"
//    )
//    public void consumeNotify(JsonNode event) {
//        log.info("Consumed event={}", event);
//        CompletableFuture.runAsync(() -> logEvent(event))
//                .exceptionally(ex -> {
//                    log.error("Something went wrong while persisting event message={}", ex.getMessage());
//                    return null;
//                });
//    }
//
//    private void logEvent(JsonNode node) {
//        auditLogService.log(
//                AuditLog.builder()
//                        .event("KAFKA-CONSUMER:" + node.get("type").asText())
//                        .message(node.get("event").asText())
//                        .status(AuditLogStatus.SUCCESS)
//                        .build()
//        );
//        log.info("Event persisted to db");
//    }
//}