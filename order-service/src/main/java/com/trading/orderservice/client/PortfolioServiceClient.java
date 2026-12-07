package com.trading.orderservice.client;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "portfolio-service", url = "${portfolio.service.url}")
public interface PortfolioServiceClient {

    // 200 = enough shares. 422 INSUFFICIENT_SHARES arrives as RemoteServiceException (Step 6 decoder)
    @GetMapping("/api/v1/portfolio/{userId}/holdings/{symbol}/check")
    void checkHoldings(@PathVariable String userId,
                       @PathVariable String symbol,
                       @RequestParam Integer quantity);
}
