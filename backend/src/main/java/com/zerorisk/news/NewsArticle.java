package com.zerorisk.news;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/** One stored article. Only today's (IST) articles are kept; older ones are deleted when the date changes. */
@Entity
@Table(name = "news_articles",
        uniqueConstraints = @UniqueConstraint(name = "uk_news_articles_uuid", columnNames = "uuid"),
        indexes = @Index(name = "idx_news_articles_news_date", columnList = "news_date"))
public class NewsArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The provider's id for the article; used to skip articles we already have. */
    @Column(nullable = false, length = 64)
    private String uuid;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, length = 1000)
    private String url;

    @Column(name = "image_url", length = 1000)
    private String imageUrl;

    @Column(length = 255)
    private String source;

    @Column(name = "published_at", nullable = false)
    private Instant publishedAt;

    /** "in" or "us": which market's news this is. */
    @Column(nullable = false, length = 8)
    private String market;

    /** Comma-separated stock symbols, e.g. "PNB.NS,PNB.BO". */
    @Column(length = 500)
    private String symbols;

    /** The IST day this article belongs to ("Today's News"). */
    @Column(name = "news_date", nullable = false)
    private LocalDate newsDate;

    @Column(name = "fetched_at", nullable = false)
    private Instant fetchedAt;

    protected NewsArticle() {
        // for JPA
    }

    public NewsArticle(NewsProvider.Article a, String market, LocalDate newsDate, Instant fetchedAt) {
        this.uuid = cut(a.uuid(), 64);
        this.title = cut(a.title(), 500);
        this.description = cut(a.description(), 2000);
        this.url = a.url();
        this.imageUrl = a.imageUrl() != null && a.imageUrl().length() <= 1000 ? a.imageUrl() : null;
        this.source = cut(a.source(), 255);
        this.publishedAt = a.publishedAt();
        this.market = market;
        this.symbols = cut(String.join(",", a.symbols()), 500);
        this.newsDate = newsDate;
        this.fetchedAt = fetchedAt;
    }

    private static String cut(String s, int max) {
        return s == null || s.length() <= max ? s : s.substring(0, max);
    }

    public String getUuid() { return uuid; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getUrl() { return url; }
    public String getImageUrl() { return imageUrl; }
    public String getSource() { return source; }
    public Instant getPublishedAt() { return publishedAt; }
    public String getMarket() { return market; }
    public LocalDate getNewsDate() { return newsDate; }

    public List<String> getSymbolList() {
        return symbols == null || symbols.isBlank() ? List.of() : Arrays.asList(symbols.split(","));
    }
}
