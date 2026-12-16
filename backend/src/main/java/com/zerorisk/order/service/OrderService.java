package com.zerorisk.order.service;

import com.zerorisk.auth.exception.NotSignedInException;
import com.zerorisk.order.dto.OrderResponse;
import com.zerorisk.order.entity.OrderType;
import com.zerorisk.order.entity.StockOrder;
import com.zerorisk.order.exception.InsufficientBalanceException;
import com.zerorisk.order.exception.NotEnoughSharesException;
import com.zerorisk.order.repository.OrderRepository;
import com.zerorisk.portfolio.entity.Holding;
import com.zerorisk.portfolio.repository.HoldingRepository;
import com.zerorisk.user.entity.User;
import com.zerorisk.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class OrderService {

    private final UserRepository users;
    private final HoldingRepository holdings;
    private final OrderRepository orders;

    public OrderService(UserRepository users, HoldingRepository holdings, OrderRepository orders) {
        this.users = users;
        this.holdings = holdings;
        this.orders = orders;
    }

    /**
     * Buys a stock. @Transactional means all steps are saved together:
     * if any step fails, the database goes back to how it was before.
     */
    @Transactional
    public OrderResponse buy(Long userId, String symbol, int quantity, BigDecimal price) {
        // 1. Load the user and lock the row, so two purchases at the same moment cannot spend the same money.
        User user = users.findByIdForUpdate(userId).orElseThrow(NotSignedInException::new);

        // 2. Enough money?
        BigDecimal cost = price.multiply(BigDecimal.valueOf(quantity));
        if (user.getBalance().compareTo(cost) < 0) {
            throw new InsufficientBalanceException();
        }

        // 3. Take the money.
        user.setBalance(user.getBalance().subtract(cost));
        users.save(user);

        // 4. Give the shares: add to the stock if the user already owns it, otherwise start a new row.
        Holding holding = holdings.findByUserIdAndSymbol(userId, symbol).orElse(null);
        if (holding == null) {
            holding = new Holding(userId, symbol, quantity, price);
        } else {
            holding.addShares(quantity, price);
        }
        holdings.save(holding);

        // 5. Remember the purchase.
        orders.save(new StockOrder(userId, OrderType.BUY, symbol, quantity, price));

        return new OrderResponse(symbol, quantity, price, user.getBalance());
    }

    /** Sells a stock. Works like buy: either all steps are saved or none. */
    @Transactional
    public OrderResponse sell(Long userId, String symbol, int quantity, BigDecimal price) {
        // 1. Load the user and lock the row, so two sales at the same moment cannot sell the same shares.
        User user = users.findByIdForUpdate(userId).orElseThrow(NotSignedInException::new);

        // 2. Does the user own enough shares?
        Holding holding = holdings.findByUserIdAndSymbol(userId, symbol).orElse(null);
        if (holding == null || holding.getQuantity() < quantity) {
            throw new NotEnoughSharesException();
        }

        // 3. Take the shares. When none are left, delete the row so the stock leaves the portfolio.
        holding.removeShares(quantity);
        if (holding.getQuantity() == 0) {
            holdings.delete(holding);
        } else {
            holdings.save(holding);
        }

        // 4. Give the money.
        BigDecimal earned = price.multiply(BigDecimal.valueOf(quantity));
        user.setBalance(user.getBalance().add(earned));
        users.save(user);

        // 5. Remember the sale.
        orders.save(new StockOrder(userId, OrderType.SELL, symbol, quantity, price));

        return new OrderResponse(symbol, quantity, price, user.getBalance());
    }
}
