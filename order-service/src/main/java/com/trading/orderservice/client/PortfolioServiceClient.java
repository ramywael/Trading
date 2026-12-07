package com.trading.orderservice.client;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "portfolio-service", url = "${portfolio.service.url}")
public interface PortfolioServiceClient {

    // TL-11B SELL saga. 422 INSUFFICIENT_SHARES arrives as RemoteServiceException (Step 6 decoder)
    @PostMapping("/api/v1/portfolio/{userId}/holdings/{symbol}/sell")
    void sellShares(@PathVariable String userId, @PathVariable String symbol, @RequestParam int quantity);

    // Compensation: puts the shares back when creditFunds fails
    @PostMapping("/api/v1/portfolio/{userId}/holdings/{symbol}/restore")
    void restoreShares(@PathVariable String userId, @PathVariable String symbol, @RequestParam int quantity);
}
