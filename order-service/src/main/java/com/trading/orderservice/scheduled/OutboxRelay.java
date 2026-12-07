package com.trading.orderservice.scheduled;

import com.trading.orderservice.entity.OutboxEvent;
import com.trading.orderservice.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxRelay {

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private final JsonMapper jsonMapper;


    // Poll delay in ms from application.yaml (outbox.relay.poll-delay-ms); 1000 if missing
    @Scheduled(fixedDelayString = "${outbox.relay.poll-delay-ms:1000}")
    public void publishPendingEvents() {
        List<OutboxEvent> outboxEventListFromDb = outboxEventRepository.findTop100BySentAtIsNullOrderByCreatedAtAsc();
        for (OutboxEvent outboxEvent : outboxEventListFromDb) {
            try {
                Map<String, Object> payload = jsonMapper.readValue(outboxEvent.getPayload(), Map.class);


                kafkaTemplate.send(outboxEvent.getTopic(), outboxEvent.getEventKey(), payload).get(); // wait for Kafka's ack

                outboxEvent.setSentAt(LocalDateTime.now());
                outboxEventRepository.save(outboxEvent);

            } catch (Exception e) {
                if (e instanceof InterruptedException) Thread.currentThread().interrupt(); // let shutdown stop us
                log.warn("Outbox publish failed for event {} (order {}), retrying next poll: {}",
                        outboxEvent.getId(), outboxEvent.getEventKey(), e.getMessage());
                return; // stop the batch: keeps events in order
            }
        }
    }
}
