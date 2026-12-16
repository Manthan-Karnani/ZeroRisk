package com.zerorisk.stock.controller;

import com.zerorisk.auth.service.AuthService;
import com.zerorisk.auth.session.UserSession;
import com.zerorisk.stock.client.YahooClient;
import com.zerorisk.stock.dto.StockPrice;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** The search on the Market page calls this, for example: /api/stocks?symbol=RELIANCE */
@RestController
public class StockController {

    private final YahooClient yahoo;
    private final AuthService authService;
    private final UserSession session;

    public StockController(YahooClient yahoo, AuthService authService, UserSession session) {
        this.yahoo = yahoo;
        this.authService = authService;
        this.session = session;
    }

    @GetMapping("/api/stocks")
    public StockPrice getStock(@RequestParam String symbol, HttpServletRequest request) {
        authService.currentUser(session.userId(request)); // not signed in: stops here with a 401 error
        return yahoo.fetchPrice(symbol.trim().toUpperCase()); // " reliance " becomes "RELIANCE"
    }
}
