package com.trading.orderservice.repository;

import com.trading.orderservice.entity.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent,String> {

    List<OutboxEvent> findTop100BySentAtIsNullOrderByCreatedAtAsc();
}
