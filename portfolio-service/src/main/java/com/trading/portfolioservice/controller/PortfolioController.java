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





    // Internal (order-service SELL saga). The gateway routes only /me, so clients can't reach these.
    @PostMapping("/{userId}/holdings/{symbol}/sell")
    public ResponseEntity<Void> sellShares(@PathVariable String userId, @PathVariable String symbol,
                                           @RequestParam int quantity) {
        portfolioService.sellShares(userId, symbol, quantity);
        return ResponseEntity.ok().build();
    }


    // Internal (order-service SELL saga). The gateway routes only /me, so clients can't reach these.
    @PostMapping("/{userId}/holdings/{symbol}/restore")
    public ResponseEntity<Void> restoreShares(@PathVariable String userId, @PathVariable String symbol,
                                           @RequestParam int quantity) {
        portfolioService.restoreShares(userId, symbol, quantity);

        return ResponseEntity.ok().build();
    }
}
