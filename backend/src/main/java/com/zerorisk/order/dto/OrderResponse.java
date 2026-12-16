package com.zerorisk.order.dto;

import java.math.BigDecimal;

/** What we send back after buying or selling: the stock, how many shares, the price of one share, and the cash the user has now. */
public class OrderResponse {
    private final String symbol;
    private final int quantity;
    private final BigDecimal pricePerShare;
    private final BigDecimal cashLeft;

    public OrderResponse(String symbol, int quantity, BigDecimal pricePerShare, BigDecimal cashLeft) {
        this.symbol = symbol;
        this.quantity = quantity;
        this.pricePerShare = pricePerShare;
        this.cashLeft = cashLeft;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getPricePerShare() {
        return pricePerShare;
    }

    public BigDecimal getCashLeft() {
        return cashLeft;
    }
}

