package com.trading.portfolioservice.controller;


import com.trading.portfolioservice.service.PortfolioService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/portfolio")
@AllArgsConstructor
public class PortfolioController {

    private PortfolioService portfolioService;


    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getMyPortfolio(@RequestHeader("X-User-Id") String userId) {

        return ResponseEntity.ok(portfolioService.getPortfolio(userId));
    }



    /*
     * Get Portfolio For the Internal Calls
     *
     *
     */

    @GetMapping("/{userId}")
    public ResponseEntity<Map<String, Object>> getUserPortfolio(@PathVariable String userId) {

        return ResponseEntity.ok(portfolioService.getPortfolio(userId));
    }


    // Internal (order-service, before a SELL): 200 if the user owns enough, else 422 INSUFFICIENT_SHARES.
    // The gateway routes only /me, so clients can't reach this.
    @GetMapping("/{userId}/holdings/{symbol}/check")
    public ResponseEntity<Void> checkHoldings(@PathVariable String userId,
                                        @PathVariable String symbol,
                                        @RequestParam Integer quantity) {
        portfolioService.checkHoldings(userId, symbol, quantity);

        return ResponseEntity.ok().build();

    }

}
