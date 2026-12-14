package com.zerorisk.order;

import com.zerorisk.auth.exception.NotSignedInException;
import com.zerorisk.portfolio.Holding;
import com.zerorisk.portfolio.HoldingRepository;
import com.zerorisk.user.User;
import com.zerorisk.user.UserRepository;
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
    public BuyResponse buy(Long userId, String symbol, int quantity, BigDecimal price) {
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
        orders.save(new StockOrder(userId, symbol, quantity, price));

        return new BuyResponse(symbol, quantity, price, user.getBalance());
    }
}
