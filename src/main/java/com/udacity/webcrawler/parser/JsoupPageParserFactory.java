package com.udacity.webcrawler.parser;

import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class JsoupPageParserFactory implements PageParserFactory {
  private final Set<String> ignoredWords;
  private final int timeoutMillis;

  public JsoupPageParserFactory(Set<String> ignoredWords, int timeoutMillis) {
    this.ignoredWords = ignoredWords.stream()
        .map(word -> word.toLowerCase(Locale.ROOT))
        .collect(Collectors.toUnmodifiableSet());
    this.timeoutMillis = timeoutMillis;
  }

  @Override
  public PageParser get(String url) {
    return new JsoupPageParser(url, ignoredWords, timeoutMillis);
  }
}
