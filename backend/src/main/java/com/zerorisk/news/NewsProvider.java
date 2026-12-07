package com.zerorisk.news;

import java.time.Instant;
import java.util.List;

/** A source of market news. Marketaux today; another provider can be added behind the same interface. */
public interface NewsProvider {

    /** One call to the provider for the latest news of a market ("in", "us", ...). Never throws. */
    FetchResult fetchLatest(String country);

    /** One article, in our own format, whatever the provider calls its fields. */
    record Article(
            String uuid,
            String title,
            String description,
            String url,
            String imageUrl,
            String source,
            Instant publishedAt,
            List<String> symbols) {
    }

    enum Status {
        OK,
        /** The provider says the daily allowance is used up. */
        LIMIT_REACHED,
        /** Network error, bad token, provider error, unreadable reply... */
        FAILED
    }

    /**
     * @param remainingCalls calls the provider says are left today, or null if it did not say
     */
    record FetchResult(Status status, List<Article> articles, Integer remainingCalls) {

        public static FetchResult ok(List<Article> articles, Integer remainingCalls) {
            return new FetchResult(Status.OK, List.copyOf(articles), remainingCalls);
        }

        public static FetchResult limitReached() {
            return new FetchResult(Status.LIMIT_REACHED, List.of(), 0);
        }

        public static FetchResult failed(Integer remainingCalls) {
            return new FetchResult(Status.FAILED, List.of(), remainingCalls);
        }
    }
}
