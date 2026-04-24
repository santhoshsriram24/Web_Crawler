package com.udacity.webcrawler.parser;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public interface PageParser {
  Result parse();

  final class Result {
    private final Map<String, Integer> wordCounts;
    private final List<String> links;

    public Result(Map<String, Integer> wordCounts, List<String> links) {
      this.wordCounts = Collections.unmodifiableMap(wordCounts);
      this.links = Collections.unmodifiableList(links);
    }

    public Map<String, Integer> getWordCounts() {
      return wordCounts;
    }

    public List<String> getLinks() {
      return links;
    }
  }
}
