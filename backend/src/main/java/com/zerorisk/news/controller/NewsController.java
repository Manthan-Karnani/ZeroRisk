package com.zerorisk.news.controller;

import com.zerorisk.auth.service.AuthService;
import com.zerorisk.auth.session.UserSession;
import com.zerorisk.news.client.MarketauxClient;
import com.zerorisk.news.dto.NewsItem;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** The "Get news" button calls this. Each request makes one call to Marketaux; nothing is stored. */
@RestController
public class NewsController {

    private final MarketauxClient marketaux;
    private final AuthService authService;
    private final UserSession session;

    public NewsController(MarketauxClient marketaux, AuthService authService, UserSession session) {
        this.marketaux = marketaux;
        this.authService = authService;
        this.session = session;
    }

    @GetMapping("/api/news")
    public List<NewsItem> getNews(HttpServletRequest request) {
        authService.currentUser(session.userId(request)); // not signed in: stops here with a 401 error
        return marketaux.fetchNews();
    }
}
