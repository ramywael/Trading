package com.trading.portfolioservice.service;

import com.trading.portfolioservice.entity.ProcessedEvent;
import com.trading.portfolioservice.repository.HoldingRepository;
import com.trading.portfolioservice.repository.ProcessedEventRepository;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** TL-10: the same order.executed twice must change the holding once. Plain Mockito, no Spring. */
class PortfolioConsumerTest {

    private final HoldingRepository holdingRepository = mock(HoldingRepository.class);
    private final ProcessedEventRepository processedEventRepository = mock(ProcessedEventRepository.class);
    private final PortfolioConsumer consumer = new PortfolioConsumer(holdingRepository, processedEventRepository);

    private final Map<String, Object> buy10Comi = Map.of(
            "orderId", "order-1", "userId", "user-1", "type", "BUY",
            "symbol", "COMI", "quantity", 10, "price", 80.5);

    @Test
    void duplicateEventIsSkipped() {
        when(processedEventRepository.existsById("order-1")).thenReturn(true);

        consumer.consumeOrderExecuted(buy10Comi);

        verifyNoInteractions(holdingRepository);                       // holding untouched
        verify(processedEventRepository, never()).save(any());
    }

    @Test
    void firstEventUpdatesTheHoldingAndIsMarked() {
        when(processedEventRepository.existsById("order-1")).thenReturn(false);
        when(holdingRepository.findByUserIdAndSymbol("user-1", "COMI")).thenReturn(Optional.empty());

        consumer.consumeOrderExecuted(buy10Comi);

        verify(holdingRepository).save(any());
        verify(processedEventRepository).save(any(ProcessedEvent.class));
    }
}
