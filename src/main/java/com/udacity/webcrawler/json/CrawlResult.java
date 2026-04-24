package com.udacity.webcrawler.json;

import java.util.Map;

public final class CrawlResult {
  private final Map<String, Integer> wordCounts;
  private final int urlsVisited;

  public CrawlResult(Map<String, Integer> wordCounts, int urlsVisited) {
    this.wordCounts = Map.copyOf(wordCounts);
    this.urlsVisited = urlsVisited;
  }

  public Map<String, Integer> getWordCounts() {
    return wordCounts;
  }

  public int getUrlsVisited() {
    return urlsVisited;
  }
}
