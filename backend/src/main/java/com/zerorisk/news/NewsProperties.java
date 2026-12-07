package com.zerorisk.news;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

/**
 * News settings (application.properties, prefix "marketaux").
 *
 * @param apiToken        Marketaux API token. Comes from MARKETAUX_API_TOKEN (backend/.env), never from code.
 * @param enabled         Whether the background news check runs at all. Off in tests.
 * @param baseUrl         Marketaux API address.
 * @param primaryCountry  Market to fetch news for ("in" = India).
 * @param fallbackCountry Market used only when the primary one returns no news ("us").
 * @param dailyCallLimit  Hard stop: never more calls than this per IST day. The free plan allows 25;
 *                        24 leaves one spare, because Marketaux may count days in a different time zone.
 * @param fetchInterval   Minimum time between two calls on the same day.
 */
@ConfigurationProperties(prefix = "marketaux")
public record NewsProperties(
        String apiToken,
        @DefaultValue("true") boolean enabled,
        @DefaultValue("https://api.marketaux.com") String baseUrl,
        @DefaultValue("in") String primaryCountry,
        @DefaultValue("us") String fallbackCountry,
        @DefaultValue("24") int dailyCallLimit,
        @DefaultValue("1h") Duration fetchInterval) {

    public boolean hasToken() {
        return apiToken != null && !apiToken.isBlank();
    }
}
