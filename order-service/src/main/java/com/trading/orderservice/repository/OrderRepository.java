package com.trading.orderservice.repository;


import com.trading.orderservice.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository

public interface OrderRepository extends JpaRepository<Order,String> {


    List<Order> findByUserIdOrderByCreatedAtDesc(String userId);

    // The owner check is part of the query: another user's order is simply "not found"
    Optional<Order> findByIdAndUserId(String id, String userId);
}
