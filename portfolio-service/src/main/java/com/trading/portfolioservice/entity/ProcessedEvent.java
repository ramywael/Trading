package com.trading.portfolioservice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * An order.executed event already applied to the holdings (Idempotent Consumer).
 * The primary key IS the duplicate check: the same orderId can't be stored twice.
 */
@Entity
@Table(name = "processed_events")
@Getter
@NoArgsConstructor // JPA needs it
public class ProcessedEvent {

    @Id
    private String orderId;

    @CreationTimestamp
    private LocalDateTime processedAt;

    public ProcessedEvent(String orderId) {
        this.orderId = orderId;
    }
}
