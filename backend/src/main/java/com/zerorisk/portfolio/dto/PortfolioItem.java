package com.zerorisk.portfolio.dto;

import java.math.BigDecimal;

/** What we send to the page for one stock the user owns. */
public class PortfolioItem {
    private final String symbol;
    private final String name;
    private final int quantity;
    private final BigDecimal buyPrice;
    private final BigDecimal price;

    public PortfolioItem(String symbol, String name, int quantity, BigDecimal buyPrice, BigDecimal price) {
        this.symbol = symbol;
        this.name = name;
        this.quantity = quantity;
        this.buyPrice = buyPrice;
        this.price = price;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getBuyPrice() {
        return buyPrice;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
