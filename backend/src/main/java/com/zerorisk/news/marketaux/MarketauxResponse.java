package com.zerorisk.news.marketaux;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** The parts of Marketaux's GET /v1/news/all reply that we use. Everything else is ignored. */
@JsonIgnoreProperties(ignoreUnknown = true)
record MarketauxResponse(List<Article> data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Article(
            String uuid,
            String title,
            String description,
            String snippet,
            String url,
            @JsonProperty("image_url") String imageUrl,
            String source,
            @JsonProperty("published_at") String publishedAt,
            List<Entity> entities) {
    }

    /** A company the article mentions, e.g. symbol "PNB.NS". */
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Entity(String symbol) {
    }
}
