package com.zerorisk.news.client;

import com.zerorisk.news.dto.NewsItem;
import com.zerorisk.news.exception.NewsException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.util.List;

/** Gets the latest Indian market news from the Marketaux API. */
@Component
public class MarketauxClient {

    private final String apiToken;
    private final RestClient http; // sends the HTTP requests

    // @Value reads a setting from application.properties.
    public MarketauxClient(@Value("${marketaux.base-url}") String baseUrl,
                           @Value("${marketaux.api-token}") String apiToken) {
        this.apiToken = apiToken;

        // Give up if Marketaux is too slow, instead of waiting forever.
        SimpleClientHttpRequestFactory timeouts = new SimpleClientHttpRequestFactory();
        timeouts.setConnectTimeout(Duration.ofSeconds(10));
        timeouts.setReadTimeout(Duration.ofSeconds(20));

        this.http = RestClient.builder().baseUrl(baseUrl).requestFactory(timeouts).build();
    }

    /** Makes one call to Marketaux and returns the articles. */
    public List<NewsItem> fetchNews() {
        if (apiToken.isBlank()) {
            throw new NewsException("The Marketaux token is missing. Set MARKETAUX_API_TOKEN in backend/.env.");
        }

        try {
            // Send the request. Spring puts apiToken in place of {token}
            // and turns the JSON reply into a MarketauxResponse object.
            MarketauxResponse response = http.get()
                    .uri("/v1/news/all?countries=in&language=en&api_token={token}", apiToken)
                    .retrieve()
                    .body(MarketauxResponse.class);

            if (response == null || response.data() == null) {
                return List.of(); // no news: an empty list
            }
            return response.data();

        } catch (RestClientResponseException e) {
            // Marketaux replied, but with an error. 402 means today's free calls are used up.
            int status = e.getStatusCode().value();
            if (status == 402) {
                throw new NewsException("Today's free Marketaux calls are used up. Try again tomorrow.");
            }
            throw new NewsException("Marketaux returned an error (HTTP " + status + ").");

        } catch (RestClientException e) {
            // No usable reply: no internet, too slow, ...
            // Never show or log e.getMessage(): it can contain the URL, and the URL contains our secret token.
            throw new NewsException("Could not get news from Marketaux. Please try again.");
        }
    }
}
