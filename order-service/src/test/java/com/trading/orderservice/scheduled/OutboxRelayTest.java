package com.trading.orderservice.scheduled;

import com.trading.orderservice.entity.OutboxEvent;
import com.trading.orderservice.repository.OutboxEventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** TL-11A: a row is marked sent only after Kafka acks; a failed send stops the batch. Plain Mockito, no Spring. */
class OutboxRelayTest {

    private final OutboxEventRepository outboxEventRepository = mock(OutboxEventRepository.class);
    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, Object> kafkaTemplate = mock(KafkaTemplate.class);
    private final OutboxRelay relay = new OutboxRelay(outboxEventRepository, kafkaTemplate, JsonMapper.builder().build());

    private final OutboxEvent event1 = OutboxEvent.create("order.executed", "order-1", "{\"orderId\":\"order-1\",\"quantity\":10}");
    private final OutboxEvent event2 = OutboxEvent.create("order.executed", "order-2", "{\"orderId\":\"order-2\",\"quantity\":5}");

    @Test
    void ackedEventIsMarkedSentAndPublishedAsAMap() {
        when(outboxEventRepository.findTop100BySentAtIsNullOrderByCreatedAtAsc()).thenReturn(List.of(event1));
        when(kafkaTemplate.send(anyString(), anyString(), any())).thenReturn(CompletableFuture.completedFuture(null));

        relay.publishPendingEvents();

        // a Map, not the raw String: the JSON on the wire stays the same as before the outbox
        verify(kafkaTemplate).send("order.executed", "order-1", Map.of("orderId", "order-1", "quantity", 10));
        assertThat(event1.getSentAt()).isNotNull();
        verify(outboxEventRepository).save(event1);
    }

    @Test
    void failedSendLeavesTheRowUnsentAndStopsTheBatch() {
        when(outboxEventRepository.findTop100BySentAtIsNullOrderByCreatedAtAsc()).thenReturn(List.of(event1, event2));
        when(kafkaTemplate.send(anyString(), anyString(), any()))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("Kafka down")));

        relay.publishPendingEvents();

        assertThat(event1.getSentAt()).isNull();                          // retried next poll
        verify(outboxEventRepository, never()).save(any());
        verify(kafkaTemplate, times(1)).send(anyString(), anyString(), any()); // event2 not tried: order kept
    }
}
