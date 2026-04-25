package com.udacity.webcrawler;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.udacity.webcrawler.json.CrawlerConfiguration;
import com.udacity.webcrawler.parser.JsoupPageParserFactory;
import com.udacity.webcrawler.parser.PageParserFactory;
import com.udacity.webcrawler.profiler.Profiler;
import com.udacity.webcrawler.profiler.ProfilerImpl;
import java.time.Clock;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.inject.Named;

public final class WebCrawlerModule extends AbstractModule {
  private final CrawlerConfiguration config;

  public WebCrawlerModule(CrawlerConfiguration config) {
    this.config = config;
  }

  @Override
  protected void configure() {
    bind(Crawler.class).to(ParallelWebCrawler.class);
  }

  @Provides
  @Singleton
  Clock provideClock() {
    return Clock.systemUTC();
  }

  @Provides
  @Singleton
  Profiler provideProfiler(Clock clock) {
    return new ProfilerImpl(clock);
  }

  @Provides
  @Singleton
  @Named("maxDepth")
  int provideMaxDepth() {
    return config.getMaxDepth();
  }

  @Provides
  @Singleton
  @Named("timeoutSeconds")
  int provideTimeoutSeconds() {
    return config.getTimeoutSeconds();
  }

  @Provides
  @Singleton
  @Named("popularWordCount")
  int providePopularWordCount() {
    return config.getPopularWordCount();
  }

  @Provides
  @Singleton
  @Named("threadCount")
  int provideThreadCount() {
    return config.getThreadCount();
  }

  @Provides
  @Singleton
  @Named("ignoredUrls")
  List<Pattern> provideIgnoredUrls() {
    return config.getIgnoredUrls().stream().map(Pattern::compile).collect(Collectors.toList());
  }

  @Provides
  @Singleton
  Set<String> provideIgnoredWords() {
    return config.getIgnoredWords().stream()
        .map(word -> word.toLowerCase(java.util.Locale.ROOT))
        .collect(Collectors.toUnmodifiableSet());
  }

  @Provides
  @Singleton
  PageParserFactory providePageParserFactory(Set<String> ignoredWords) {
    return new JsoupPageParserFactory(ignoredWords, config.getParserTimeoutMillis());
  }
}
