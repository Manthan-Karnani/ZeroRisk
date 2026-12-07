package com.zerorisk.news.marketaux;

import com.zerorisk.news.NewsProperties;
import com.zerorisk.news.NewsProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Calls Marketaux. Every call to {@link #fetchLatest} is exactly one HTTP request: no retries here,
 * because the daily allowance is tiny. Deciding whether to call at all is {@code NewsFetcher}'s job.
 *
 * Marketaux only accepts the token in the URL (?api_token=...). Error messages from the HTTP client
 * include the URL, so they are never logged: only the error type is.
 */
@Component
public class MarketauxClient implements NewsProvider {

    private static final Logger log = LoggerFactory.getLogger(MarketauxClient.class);
    private static final int MAX_SYMBOLS = 5;

    private final NewsProperties props;
    private final RestClient http;

    public MarketauxClient(NewsProperties props) {
        this.props = props;
        HttpClient jdkClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(jdkClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(20));
        this.http = RestClient.builder().baseUrl(props.baseUrl()).requestFactory(requestFactory).build();
    }

    @Override
    public FetchResult fetchLatest(String country) {
        try {
            return http.get()
                    .uri(uri -> uri.path("/v1/news/all")
                            .queryParam("countries", country)
                            .queryParam("language", "en")
                            .queryParam("api_token", props.apiToken())
                            .build())
                    .exchange((request, response) -> {
                        int status = response.getStatusCode().value();
                        Integer remaining = parseIntOrNull(response.getHeaders().getFirst("X-UsageLimit-Remaining"));

                        if (status == 402) {
                            log.warn("Marketaux: daily usage limit reached (HTTP 402)");
                            return FetchResult.limitReached();
                        }
                        if (status != 200) {
                            log.warn("Marketaux: request failed with HTTP {}", status);
                            return FetchResult.failed(remaining);
                        }
                        MarketauxResponse body = response.bodyTo(MarketauxResponse.class);
                        List<Article> articles = body == null || body.data() == null ? List.of() : toArticles(body.data());
                        log.info("Marketaux: {} articles for '{}', {} calls left today (Marketaux count)",
                                articles.size(), country, remaining == null ? "?" : remaining);
                        return FetchResult.ok(articles, remaining);
                    });
        } catch (RuntimeException e) {
            // Do not log e.getMessage(): it can contain the request URL, and with it the token.
            log.warn("Marketaux: request failed ({})", e.getClass().getSimpleName());
            return FetchResult.failed(null);
        }
    }

    private static List<Article> toArticles(List<MarketauxResponse.Article> data) {
        List<Article> out = new ArrayList<>();
        for (MarketauxResponse.Article a : data) {
            Instant publishedAt = parseInstantOrNull(a.publishedAt());
            if (isBlank(a.uuid()) || isBlank(a.title()) || !isWebUrl(a.url()) || publishedAt == null) {
                continue; // incomplete or unsafe: skip rather than show something broken
            }
            List<String> symbols = a.entities() == null ? List.of() : a.entities().stream()
                    .map(MarketauxResponse.Entity::symbol)
                    .filter(Objects::nonNull)
                    .distinct()
                    .limit(MAX_SYMBOLS)
                    .toList();
            out.add(new Article(
                    a.uuid(),
                    a.title().strip(),
                    isBlank(a.description()) ? a.snippet() : a.description(),
                    a.url(),
                    isWebUrl(a.imageUrl()) ? a.imageUrl() : null,
                    a.source(),
                    publishedAt,
                    symbols));
        }
        return out;
    }

    private static boolean isWebUrl(String url) {
        return url != null && (url.startsWith("https://") || url.startsWith("http://"));
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static Integer parseIntOrNull(String s) {
        try {
            return s == null ? null : Integer.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Instant parseInstantOrNull(String s) {
        try {
            return s == null ? null : Instant.parse(s);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
