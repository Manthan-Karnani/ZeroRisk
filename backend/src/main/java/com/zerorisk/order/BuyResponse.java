package com.zerorisk.order;

import java.math.BigDecimal;

/** What we send back after a purchase: what was bought, the price of one share, and the cash left. */
public class BuyResponse {
    private final String symbol;
    private final int quantity;
    private final BigDecimal pricePerShare;
    private final BigDecimal cashLeft;

    public BuyResponse(String symbol, int quantity, BigDecimal pricePerShare, BigDecimal cashLeft) {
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

