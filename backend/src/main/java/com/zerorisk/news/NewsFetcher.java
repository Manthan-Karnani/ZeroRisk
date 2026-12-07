package com.zerorisk.news;

import com.zerorisk.news.NewsProvider.FetchResult;
import com.zerorisk.news.NewsProvider.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Decides whether to call the news provider, and stores what comes back.
 *
 * Rules, checked in this order every time {@link #check()} runs (at startup and every few minutes):
 *  1. New IST day: delete the previous day's news and reset the call counter.
 *  2. Never call when today's counter has reached the daily limit, or the provider said its limit
 *     is reached (HTTP 402, or 0 calls remaining). This holds until the next IST day.
 *  3. Never call when the last call (successful or not) was less than an hour ago, on the same day.
 *  4. Otherwise: count the call and save that to the database first, then make it.
 *     If the primary market (India) returns nothing, try the fallback market (US), within the same limits.
 */
@Service
public class NewsFetcher {

    public static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    private static final Logger log = LoggerFactory.getLogger(NewsFetcher.class);

    private final NewsProvider provider;
    private final NewsArticleRepository articles;
    private final NewsFetchStateRepository states;
    private final NewsProperties props;
    private final Clock clock;

    public NewsFetcher(NewsProvider provider, NewsArticleRepository articles, NewsFetchStateRepository states,
                       NewsProperties props, Clock clock) {
        this.provider = provider;
        this.articles = articles;
        this.states = states;
        this.props = props;
        this.clock = clock;
    }

    /** "synchronized": two checks never run at once, so two calls can never slip past the limit together. */
    public synchronized void check() {
        Instant now = clock.instant();
        LocalDate today = istDate(now);
        NewsFetchState state = states.findById(NewsFetchState.SINGLETON_ID).orElseGet(NewsFetchState::new);

        // 1. New day: yesterday's news goes, the counter starts again.
        if (!today.equals(state.newsDate)) {
            int deleted = articles.deleteAllNotFrom(today);
            if (deleted > 0) log.info("News: new day {}, deleted {} articles from earlier days", today, deleted);
            state.newsDate = today;
        }
        if (!today.equals(state.counterDate)) {
            state.counterDate = today;
            state.callsToday = 0;
        }
        states.save(state);

        if (!props.hasToken()) {
            log.warn("News: MARKETAUX_API_TOKEN is not set, so no news is fetched");
            return;
        }

        boolean newDay = state.lastAttemptAt == null || !today.equals(istDate(state.lastAttemptAt));
        boolean intervalPassed = state.lastAttemptAt == null
                || !now.isBefore(state.lastAttemptAt.plus(props.fetchInterval()));
        if (!newDay && !intervalPassed) {
            return; // 3. called less than an hour ago
        }

        // 4. Primary market first; the fallback only if the primary call worked but had no news.
        FetchResult result = callIfAllowed(state, props.primaryCountry(), today, now);
        if (result != null && result.status() == Status.OK && result.articles().isEmpty()
                && props.fallbackCountry() != null && !props.fallbackCountry().isBlank()) {
            log.info("News: no '{}' news, trying '{}'", props.primaryCountry(), props.fallbackCountry());
            callIfAllowed(state, props.fallbackCountry(), today, now);
        }
    }

    /** Makes one call if the limits allow it. Returns null when it did not call. */
    private FetchResult callIfAllowed(NewsFetchState state, String country, LocalDate today, Instant now) {
        // 2. Hard stops for the rest of the day.
        if (today.equals(state.blockedOn)) {
            return null;
        }
        if (state.callsToday >= props.dailyCallLimit()) {
            log.info("News: daily limit of {} calls reached, no more calls until tomorrow (IST)", props.dailyCallLimit());
            return null;
        }

        // Count the call and save it BEFORE calling, so even a crash mid-call is counted.
        state.callsToday++;
        state.lastAttemptAt = now;
        states.save(state);

        FetchResult result = provider.fetchLatest(country);

        if (result.status() == Status.LIMIT_REACHED
                || (result.remainingCalls() != null && result.remainingCalls() <= 0)) {
            state.blockedOn = today;
            log.warn("News: provider allowance used up, no more calls until tomorrow (IST)");
        }
        if (result.status() == Status.OK) {
            int added = 0;
            for (NewsProvider.Article a : result.articles()) {
                if (!articles.existsByUuid(a.uuid())) {
                    articles.save(new NewsArticle(a, country, today, now));
                    added++;
                }
            }
            state.lastSuccessAt = now;
            log.info("News: stored {} new '{}' articles (call {} of {} today)",
                    added, country, state.callsToday, props.dailyCallLimit());
        }
        states.save(state);
        return result;
    }

    static LocalDate istDate(Instant instant) {
        return LocalDate.ofInstant(instant, IST);
    }
}
