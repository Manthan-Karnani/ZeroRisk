package com.zerorisk.news.marketaux;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.zerorisk.news.NewsItem;

import java.util.List;

/** Marketaux replies with { "meta": {...}, "data": [ article, article, ... ] }. We only need "data". */
@JsonIgnoreProperties(ignoreUnknown = true)
record MarketauxResponse(List<NewsItem> data) {
}
