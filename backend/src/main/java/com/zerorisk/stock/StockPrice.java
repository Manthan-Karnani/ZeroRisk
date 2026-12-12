package com.zerorisk.stock;

import java.math.BigDecimal;

/** What we send to the page for one stock. */
public record StockPrice(String symbol, String name, BigDecimal price) {
}
