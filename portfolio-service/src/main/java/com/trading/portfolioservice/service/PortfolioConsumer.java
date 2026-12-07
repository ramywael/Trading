package com.trading.portfolioservice.service;


import com.trading.common.exception.BusinessException;
import com.trading.portfolioservice.entity.Holding;
import com.trading.portfolioservice.entity.ProcessedEvent;
import com.trading.portfolioservice.exception.PortfolioErrorCode;
import com.trading.portfolioservice.repository.HoldingRepository;
import com.trading.portfolioservice.repository.ProcessedEventRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@Service
@AllArgsConstructor
@Slf4j
public class PortfolioConsumer {


    private HoldingRepository holdingRepository;
    private ProcessedEventRepository processedEventRepository;

    // Kafka delivers at least once, so the same event can arrive twice (Idempotent Consumer).
    // @Transactional: the holding change and the ProcessedEvent marker commit together, or neither does.
    @KafkaListener(topics = "order.executed")
    @Transactional
    public void consumeOrderExecuted(@Payload Map<String, Object> payLoad) {
        String orderId = (String) payLoad.get("orderId");
        if (processedEventRepository.existsById(orderId)) {
            log.info("Order {} already processed, skipping duplicate", orderId);
            return;
        }

        String symbol = (String) payLoad.get("symbol");
        String userId = (String) payLoad.get("userId");
        String type = (String) payLoad.get("type");


        // JSON numbers arrive as Integer/Double, not String: a (String) cast would throw
        int quantity = ((Number) payLoad.get("quantity")).intValue();

        // toString() first: new BigDecimal(String) keeps the exact value (valueOf(double) can add noise)
        BigDecimal price = new BigDecimal(payLoad.get("price").toString());


        log.info("Updating Portfolio - user: {} {} x {} at {}", userId, symbol, quantity, price);

        if (type.equalsIgnoreCase("buy")) {
            addHolding(userId, price, symbol, quantity);
        } else if (type.equalsIgnoreCase("sell")) {
            removeHolding(userId, symbol, quantity);
        }

        // Two duplicates at the same moment: the second INSERT fails on the primary key,
        // its transaction rolls back (holding change too), and the retry skips it above
        processedEventRepository.save(new ProcessedEvent(orderId));
    }

    /**
     * Add Or Update The Stocks While
     * Making A Buy Order Type
     *
     * @param userId
     * @param price
     * @param symbol
     * @param quantity
     */
    private void addHolding(String userId, BigDecimal price, String symbol, int quantity) {
        Holding holding = holdingRepository.findByUserIdAndSymbol(userId, symbol)
                .orElse(null);

        if (holding == null) {
            // First Time to Buy This Stock
            holding = new Holding();
            holding.setUserId(userId);
            holding.setSymbol(symbol);
            holding.setCompanyName(symbol); // ponytail: the event has no company name; add it to order.executed if needed
            holding.setQuantity(quantity);
            holding.setTotalInvested(BigDecimal.valueOf(quantity).multiply(price));
            holding.setAverageBuyPrice(price);
        } else {
            // Already HAVING THIS Stock -update average price

            int newQuantity = holding.getQuantity() + quantity;

            // old total + this purchase   e.g. 1500 + 10 x 170 = 3200
            BigDecimal newTotalInvested = holding.getTotalInvested()
                    .add(price.multiply(BigDecimal.valueOf(quantity)));

            // average = total paid / shares owned   e.g. 3200 / 20 = 160
            BigDecimal newAvgPrice = newTotalInvested.divide(BigDecimal.valueOf(newQuantity), 4, RoundingMode.HALF_UP);

            holding.setAverageBuyPrice(newAvgPrice);
            holding.setQuantity(newQuantity);
            holding.setTotalInvested(newTotalInvested);

        }

        holdingRepository.save(holding);
        log.info("Stock Updated: {} {} shares of {}", userId, holding.getQuantity(), symbol);
    }


    private void removeHolding(String userId, String symbol, int quantity) {
        Holding holding = holdingRepository.findByUserIdAndSymbol(userId, symbol)
                .orElseThrow(() -> new BusinessException(
                        PortfolioErrorCode.HOLDING_NOT_FOUND,symbol
                ));

        if (holding.getQuantity() < quantity) {
            throw new BusinessException(PortfolioErrorCode.INSUFFICIENT_SHARES,symbol,holding.getQuantity(),quantity);
        }


        int newQuantity = holding.getQuantity() - quantity;

        if (newQuantity == 0) {
            holdingRepository.delete(holding);
            log.info("Holding remove: {} sold all {}", userId, symbol);
        } else {
            BigDecimal newTotalInvested = holding.getAverageBuyPrice()
                    .multiply(BigDecimal.valueOf(newQuantity));

            holding.setQuantity(newQuantity);
            holding.setTotalInvested(newTotalInvested);
            holdingRepository.save(holding);

            log.info("Holding Reduces : {} now has {} shares of {}", userId, newQuantity, symbol);
        }

    }
}
