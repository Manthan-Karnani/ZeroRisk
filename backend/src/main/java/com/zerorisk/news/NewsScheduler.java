package com.zerorisk.news;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Runs the news check 10 seconds after startup, then every 5 minutes.
 * A check is only a database lookup; Marketaux is called at most once an hour (see NewsFetcher).
 * Checking often just means the hourly call and the midnight reset happen on time.
 * Turned off with marketaux.enabled=false (the tests do this, so they never call Marketaux).
 */
@Component
@ConditionalOnProperty(prefix = "marketaux", name = "enabled", havingValue = "true", matchIfMissing = true)
public class NewsScheduler {

    private final NewsFetcher fetcher;

    public NewsScheduler(NewsFetcher fetcher) {
        this.fetcher = fetcher;
    }

    @Scheduled(initialDelay = 10, fixedDelay = 300, timeUnit = TimeUnit.SECONDS)
    public void run() {
        fetcher.check();
    }
}
