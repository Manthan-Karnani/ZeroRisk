package com.zerorisk.news.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.zerorisk.news.dto.NewsItem;

import java.util.List;

/** Marketaux replies with { "meta": {...}, "data": [ article, article, ... ] }. We only need "data". */
@JsonIgnoreProperties(ignoreUnknown = true)
record MarketauxResponse(List<NewsItem> data) {
}
