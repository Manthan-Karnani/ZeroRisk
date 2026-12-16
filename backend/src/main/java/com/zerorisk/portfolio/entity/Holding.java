package com.zerorisk.portfolio.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** One row of the "holdings" table: a stock that a user owns. A user has at most one row per stock. */
@Entity
@Table(name = "holdings", uniqueConstraints = @UniqueConstraint(name = "uk_holdings_user_symbol", columnNames = {"user_id", "symbol"}))
public class Holding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Which user owns the stock (users.id). */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Column(nullable = false)
    private int quantity;

    /** Price the user paid for one share, in INR. The average when the stock was bought more than once. */
    @Column(name = "buy_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal buyPrice;

    protected Holding() {
        // for JPA
    }

    public Holding(Long userId, String symbol, int quantity, BigDecimal buyPrice) {
        this.userId = userId;
        this.symbol = symbol;
        this.quantity = quantity;
        this.buyPrice = buyPrice;
    }

    /** Adds newly bought shares. Example: 10 shares at 3000, then 10 more at 3200, gives 20 shares at 3100. */
    public void addShares(int newQuantity, BigDecimal newPrice) {
        BigDecimal oldCost = buyPrice.multiply(BigDecimal.valueOf(quantity));
        BigDecimal newCost = newPrice.multiply(BigDecimal.valueOf(newQuantity));
        this.quantity += newQuantity;
        this.buyPrice = oldCost.add(newCost).divide(BigDecimal.valueOf(quantity), 2, RoundingMode.HALF_UP);
    }

    /** Takes away sold shares. The buy price of the shares that are left stays the same. */
    public void removeShares(int soldQuantity) {
        this.quantity -= soldQuantity;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getBuyPrice() {
        return buyPrice;
    }
}
