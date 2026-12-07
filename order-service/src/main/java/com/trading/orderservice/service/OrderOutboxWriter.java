package com.trading.orderservice.service;

import com.trading.orderservice.entity.Order;
import com.trading.orderservice.entity.OutboxEvent;
import com.trading.orderservice.repository.OrderRepository;
import com.trading.orderservice.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.HashMap;
import java.util.Map;

/*
 * Transactional Outbox (write side): the order's new status and its event row
 * commit together or not at all, so an event can't be lost between the DB and Kafka.
 * A separate bean on purpose: a this.saveWithEvent() call from OrderService would skip the proxy (no transaction).
 */
@Service
@RequiredArgsConstructor
public class OrderOutboxWriter {

    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final JsonMapper jsonMapper;

    @Transactional
    public Order saveWithEvent(Order order, String topic) {
        Order saved = orderRepository.save(order);
        // Jackson 3 throws an unchecked JacksonException: it rolls back both rows
        String payload = jsonMapper.writeValueAsString(toPayload(saved));
        outboxEventRepository.save(OutboxEvent.create(topic, saved.getId(), payload));
        return saved;
    }

    // Same JSON as the old publishOrderEvent, so portfolio's consumer doesn't change
    private Map<String, Object> toPayload(Order order) {

        Map<String, Object> event = new HashMap<>();
        event.put("orderId", order.getId());
        event.put("userId", order.getUserId());
        event.put("type", order.getOrderType());
        event.put("symbol", order.getSymbol());
        event.put("status", order.getOrderStatus().name());
        event.put("price", order.getPrice());
        event.put("quantity", order.getQuantity());
        event.put("totalAmount", order.getTotalAmount());
        if (order.getFailedReason() != null) event.put("reason", order.getFailedReason());
        return event;
    }
}
