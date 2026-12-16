package com.zerorisk.news.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * One news article.
 *
 * Marketaux writes "image_url", but our code uses "imageUrl". @JsonAlias connects the two names.
 * Marketaux also sends fields we do not need. @JsonIgnoreProperties skips them.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record NewsItem(
        String title,
        String description,
        String url,
        @JsonAlias("image_url") String imageUrl,
        String source,
        @JsonAlias("published_at") String publishedAt) {
}
