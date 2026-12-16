package com.zerorisk.portfolio.controller;

import com.zerorisk.auth.service.AuthService;
import com.zerorisk.auth.session.UserSession;
import com.zerorisk.portfolio.dto.PortfolioItem;
import com.zerorisk.portfolio.entity.Holding;
import com.zerorisk.portfolio.repository.HoldingRepository;
import com.zerorisk.stock.client.YahooClient;
import com.zerorisk.stock.dto.StockPrice;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/** The Portfolio page calls this to get the stocks the signed-in user owns. */
@RestController
public class PortfolioController {

    private final HoldingRepository holdings;
    private final YahooClient yahoo;
    private final AuthService authService;
    private final UserSession session;

    public PortfolioController(HoldingRepository holdings, YahooClient yahoo, AuthService authService, UserSession session) {
        this.holdings = holdings;
        this.yahoo = yahoo;
        this.authService = authService;
        this.session = session;
    }

    @GetMapping("/api/portfolio")
    public List<PortfolioItem> getPortfolio(HttpServletRequest request) {
        // 1. Who is asking? (not signed in: stops here with a 401 error)
        Long userId = authService.currentUser(session.userId(request)).getId();

        // 2. Take this user's stocks from the database and add today's price to each one.
        List<PortfolioItem> items = new ArrayList<>();
        for (Holding holding : holdings.findByUserId(userId)) {
            StockPrice stock = yahoo.fetchPrice(holding.getSymbol());
            items.add(new PortfolioItem(
                    holding.getSymbol(),
                    stock.name(),
                    holding.getQuantity(),
                    holding.getBuyPrice(),
                    stock.price()));
        }

        // 3. Send the list to the page. It is empty when the user owns nothing.
        return items;
    }
}
