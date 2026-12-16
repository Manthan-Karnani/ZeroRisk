package com.zerorisk.order.controller;

import com.zerorisk.auth.service.AuthService;
import com.zerorisk.auth.session.UserSession;
import com.zerorisk.order.dto.OrderRequest;
import com.zerorisk.order.dto.OrderResponse;
import com.zerorisk.order.service.OrderService;
import com.zerorisk.stock.client.YahooClient;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** The Buy button (Market page) and the Sell button (Portfolio page) call this. */
@RestController
public class OrderController {

    private final OrderService orderService;
    private final YahooClient yahoo;
    private final AuthService authService;
    private final UserSession session;

    public OrderController(OrderService orderService, YahooClient yahoo, AuthService authService, UserSession session) {
        this.orderService = orderService;
        this.yahoo = yahoo;
        this.authService = authService;
        this.session = session;
    }

    @PostMapping("/api/orders/buy")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse buy(@Valid @RequestBody OrderRequest body, HttpServletRequest request) {
        // 1. Who is buying? It comes from the session, so nobody can buy with another user's money.
        Long userId = authService.currentUser(session.userId(request)).getId();

        // 2. Get the price ourselves. This happens before the transaction, so a slow Yahoo never keeps the database locked.
        String symbol = body.symbol().trim().toUpperCase();
        BigDecimal price = yahoo.fetchPrice(symbol).price().setScale(2, RoundingMode.HALF_UP);

        // 3. Buy.
        return orderService.buy(userId, symbol, body.quantity(), price);
    }

    @PostMapping("/api/orders/sell")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse sell(@Valid @RequestBody OrderRequest body, HttpServletRequest request) {
        // Same steps as buy: who is selling, what is the price now, sell.
        Long userId = authService.currentUser(session.userId(request)).getId();

        String symbol = body.symbol().trim().toUpperCase();
        BigDecimal price = yahoo.fetchPrice(symbol).price().setScale(2, RoundingMode.HALF_UP);

        return orderService.sell(userId, symbol, body.quantity(), price);
    }
}
