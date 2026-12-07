package com.zerorisk.news;

import com.zerorisk.auth.AuthService;
import com.zerorisk.auth.UserSession;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Today's news, from our own database. Never calls Marketaux, however often it is requested. */
@RestController
@RequestMapping("/api/news")
public class NewsController {

    private final NewsArticleRepository articles;
    private final NewsFetchStateRepository states;
    private final AuthService authService;
    private final UserSession session;
    private final Clock clock;

    public NewsController(NewsArticleRepository articles, NewsFetchStateRepository states,
                          AuthService authService, UserSession session, Clock clock) {
        this.articles = articles;
        this.states = states;
        this.authService = authService;
        this.session = session;
        this.clock = clock;
    }

    public record NewsItem(String title, String description, String url, String imageUrl, String source,
                           Instant publishedAt, String market, List<String> symbols) {
    }

    /** updatedAt is null when there has been no successful update yet today. */
    public record NewsResponse(LocalDate date, Instant updatedAt, List<NewsItem> articles) {
    }

    @GetMapping
    public NewsResponse today(HttpServletRequest http) {
        authService.currentUser(session.userId(http)); // 401 unless signed in

        LocalDate today = NewsFetcher.istDate(clock.instant());
        Instant updatedAt = states.findById(NewsFetchState.SINGLETON_ID)
                .map(NewsFetchState::getLastSuccessAt)
                .filter(t -> NewsFetcher.istDate(t).equals(today))
                .orElse(null);

        // Filter by date here too, so yesterday's news never shows even before the cleanup has run.
        List<NewsItem> items = articles.findByNewsDateOrderByPublishedAtDesc(today).stream()
                .map(a -> new NewsItem(a.getTitle(), a.getDescription(), a.getUrl(), a.getImageUrl(),
                        a.getSource(), a.getPublishedAt(), a.getMarket(), a.getSymbolList()))
                .toList();
        return new NewsResponse(today, updatedAt, items);
    }
}
