package com.trading.orderservice.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "outbox_events",indexes = @Index(name = "idx_outbox_sent_at", columnList = "sentAt, createdAt"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Setter
@Getter
public class OutboxEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false) // order executed or order.failed
    private String topic;

    @Column(nullable = false)  // The orderId. It's the Kafka key, so all events of one order go to the same partition, in order.
    private String eventKey;

    @Column(nullable = false, columnDefinition = "TEXT") //The event as JSON. TEXT because a varchar(255) could truncate it.
    private String payload;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime sentAt;



    public static OutboxEvent create(String topic,String eventKey,String payload){
        OutboxEvent event = new OutboxEvent();
        event.topic = topic;
        event.eventKey = eventKey;
        event.payload = payload;
        return event;
    }




}
