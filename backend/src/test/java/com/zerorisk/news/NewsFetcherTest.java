package com.zerorisk.news;

import com.zerorisk.news.NewsProvider.Article;
import com.zerorisk.news.NewsProvider.FetchResult;
import com.zerorisk.support.MutableClock;
import com.zerorisk.support.TestClockConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import({TestClockConfig.class, NewsFetcherTest.FakeProviderConfig.class})
@TestPropertySource(properties = "marketaux.api-token=test-token") // fake token; the provider is fake too
class NewsFetcherTest {

    /** Stands in for Marketaux: records every call, answers whatever the test sets. */
    static class FakeProvider implements NewsProvider {
        final List<String> calls = new ArrayList<>();
        Function<String, FetchResult> answer = country -> FetchResult.ok(List.of(article("a-" + country)), 20);

        @Override
        public FetchResult fetchLatest(String country) {
            calls.add(country);
            return answer.apply(country);
        }
    }

    @TestConfiguration
    static class FakeProviderConfig {
        @Bean
        @Primary
        FakeProvider fakeProvider() {
            return new FakeProvider();
        }
    }

    static Article article(String uuid) {
        return new Article(uuid, "Title " + uuid, "Desc", "https://example.com/" + uuid, null, "example.com",
                Instant.parse("2026-01-01T09:00:00Z"), List.of("PNB.NS"));
    }

    // MutableClock starts at 2026-01-01T10:00Z = 15:30 IST. IST midnight is 18:30 UTC.
    private static final Instant JUST_BEFORE_IST_MIDNIGHT = Instant.parse("2026-01-01T18:20:00Z"); // 23:50 IST
    private static final Instant JUST_AFTER_IST_MIDNIGHT = Instant.parse("2026-01-01T18:35:00Z");  // 00:05 IST

    @Autowired private NewsFetcher fetcher;
    @Autowired private FakeProvider provider;
    @Autowired private MutableClock clock;
    @Autowired private NewsArticleRepository articles;
    @Autowired private NewsFetchStateRepository states;

    @BeforeEach
    void setUp() {
        articles.deleteAll();
        states.deleteAll();
        clock.reset();
        provider.calls.clear();
        provider.answer = country -> FetchResult.ok(List.of(article("a-" + clock.instant())), 20);
    }

    private NewsFetchState state() {
        return states.findById(NewsFetchState.SINGLETON_ID).orElseThrow();
    }

    @Test
    void firstCheckFetchesIndianNewsAndStoresIt() {
        fetcher.check();

        assertThat(provider.calls).containsExactly("in");
        assertThat(articles.findAll()).hasSize(1).first()
                .satisfies(a -> assertThat(a.getMarket()).isEqualTo("in"));
        assertThat(state().getCallsToday()).isEqualTo(1);
    }

    @Test
    void doesNotCallAgainWithinTheHour() {
        fetcher.check();
        clock.advance(Duration.ofMinutes(59));
        fetcher.check();
        fetcher.check();

        assertThat(provider.calls).hasSize(1);
    }

    @Test
    void callsAgainOnceAnHourHasPassed() {
        fetcher.check();
        clock.advance(Duration.ofHours(1));
        fetcher.check();

        assertThat(provider.calls).hasSize(2);
        assertThat(articles.findAll()).hasSize(2);
    }

    @Test
    void sameArticleIsNotStoredTwice() {
        provider.answer = country -> FetchResult.ok(List.of(article("same")), 20);
        fetcher.check();
        clock.advance(Duration.ofHours(1));
        fetcher.check();

        assertThat(provider.calls).hasSize(2);
        assertThat(articles.findAll()).hasSize(1);
    }

    @Test
    void stopsAtTheDailyLimitEvenWhenHoursAreLeft() {
        // 24 calls with no gap check would need a 24-hour day; set the counter as if 23 were made.
        fetcher.check();
        NewsFetchState s = state();
        s.callsToday = 24;
        states.save(s);

        clock.advance(Duration.ofHours(1));
        fetcher.check();

        assertThat(provider.calls).hasSize(1); // only the first one
    }

    @Test
    void counterResetsOnTheNextIstDay() {
        fetcher.check();
        NewsFetchState s = state();
        s.callsToday = 24;
        states.save(s);

        clock.set(JUST_AFTER_IST_MIDNIGHT);
        fetcher.check();

        assertThat(provider.calls).hasSize(2);
        assertThat(state().getCallsToday()).isEqualTo(1);
    }

    @Test
    void newDayDeletesYesterdaysNewsAndFetchesEvenWithinTheHour() {
        clock.set(JUST_BEFORE_IST_MIDNIGHT);
        fetcher.check();
        assertThat(articles.findAll()).hasSize(1);

        clock.set(JUST_AFTER_IST_MIDNIGHT); // only 15 minutes later, but a new IST day
        fetcher.check();

        assertThat(provider.calls).hasSize(2);
        assertThat(articles.findAll()).hasSize(1)
                .allSatisfy(a -> assertThat(a.getNewsDate()).isEqualTo(NewsFetcher.istDate(JUST_AFTER_IST_MIDNIGHT)));
    }

    @Test
    void failedCallStillCountsAndIsNotRetriedWithinTheHour() {
        provider.answer = country -> FetchResult.failed(null);
        fetcher.check();
        clock.advance(Duration.ofMinutes(30));
        fetcher.check();

        assertThat(provider.calls).hasSize(1);
        assertThat(state().getCallsToday()).isEqualTo(1);
        assertThat(state().getLastSuccessAt()).isNull();
    }

    @Test
    void providerLimitReachedStopsCallsForTheRestOfTheDay() {
        provider.answer = country -> FetchResult.limitReached();
        fetcher.check();
        clock.advance(Duration.ofHours(2));
        fetcher.check();

        assertThat(provider.calls).hasSize(1);

        clock.set(JUST_AFTER_IST_MIDNIGHT);
        provider.answer = country -> FetchResult.ok(List.of(article("x")), 20);
        fetcher.check();
        assertThat(provider.calls).hasSize(2); // next day: allowed again
    }

    @Test
    void zeroRemainingCallsStopsCallsForTheRestOfTheDay() {
        provider.answer = country -> FetchResult.ok(List.of(article("last")), 0);
        fetcher.check();
        clock.advance(Duration.ofHours(2));
        fetcher.check();

        assertThat(provider.calls).hasSize(1);
        assertThat(articles.findAll()).hasSize(1); // the articles from that last call are kept
    }

    @Test
    void emptyIndianNewsFallsBackToUsNews() {
        provider.answer = country -> country.equals("in")
                ? FetchResult.ok(List.of(), 20)
                : FetchResult.ok(List.of(article("us-1")), 19);
        fetcher.check();

        assertThat(provider.calls).containsExactly("in", "us");
        assertThat(articles.findAll()).singleElement().satisfies(a -> assertThat(a.getMarket()).isEqualTo("us"));
        assertThat(state().getCallsToday()).isEqualTo(2);
    }

    @Test
    void fallbackRespectsTheDailyLimit() {
        provider.answer = country -> FetchResult.ok(List.of(), 20);
        fetcher.check();
        NewsFetchState s = state();
        s.callsToday = 23;
        states.save(s);
        provider.calls.clear();

        clock.advance(Duration.ofHours(1));
        fetcher.check();

        assertThat(provider.calls).containsExactly("in"); // call 24; no room left for the US fallback
    }
}
