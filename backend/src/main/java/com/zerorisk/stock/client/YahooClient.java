package com.zerorisk.stock.client;

import com.zerorisk.stock.dto.StockPrice;
import com.zerorisk.stock.exception.StockException;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.databind.JsonNode;

import java.time.Duration;

/** Gets stock prices from Yahoo Finance. No API key is needed. */
@Component
public class YahooClient {

    private final RestClient http; // sends the HTTP requests

    public YahooClient() {
        // Give up if Yahoo is too slow, instead of waiting forever.
        SimpleClientHttpRequestFactory timeouts = new SimpleClientHttpRequestFactory();
        timeouts.setConnectTimeout(Duration.ofSeconds(10));
        timeouts.setReadTimeout(Duration.ofSeconds(10));

        this.http = RestClient.builder()
                .baseUrl("https://query1.finance.yahoo.com")
                .defaultHeader("User-Agent", "Mozilla/5.0") // Yahoo refuses requests without this
                .requestFactory(timeouts)
                .build();
    }

    /** Gets the price of one NSE stock, for example "RELIANCE". */
    public StockPrice fetchPrice(String symbol) {
        try {
            // Yahoo adds ".NS" to the name of every NSE stock, for example RELIANCE.NS
            JsonNode reply = http.get()
                    .uri("/v8/finance/chart/{symbol}.NS?range=1d&interval=1d", symbol)
                    .retrieve()
                    .body(JsonNode.class);

            // The reply is a big JSON. The part we need is at chart -> result -> first item -> meta.
            JsonNode meta = reply.at("/chart/result/0/meta");

            return new StockPrice(
                    symbol,
                    meta.path("longName").asString(symbol), // no name in the reply: use the symbol
                    meta.required("regularMarketPrice").decimalValue());

        } catch (HttpClientErrorException.NotFound e) {
            // Yahoo answers 404 when the stock does not exist.
            throw new StockException(HttpStatus.NOT_FOUND, "No NSE stock found for \"" + symbol + "\".");

        } catch (RestClientException e) {
            // No internet, Yahoo is too slow, too many requests, ...
            throw new StockException(HttpStatus.BAD_GATEWAY, "Could not get the price right now. Please try again.");
        }
    }
}
