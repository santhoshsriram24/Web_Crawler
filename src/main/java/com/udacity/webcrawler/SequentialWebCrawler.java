package com.udacity.webcrawler;

import com.udacity.webcrawler.json.CrawlResult;
import com.udacity.webcrawler.parser.PageParser;
import com.udacity.webcrawler.parser.PageParserFactory;
import com.udacity.webcrawler.profiler.Profiled;
import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import javax.inject.Inject;
import javax.inject.Named;

public final class SequentialWebCrawler implements Crawler {
  private final Clock clock;
  private final int timeoutSeconds;
  private final int popularWordCount;
  private final int maxDepth;
  private final List<Pattern> ignoredUrls;
  private final PageParserFactory pageParserFactory;

  @Inject
  public SequentialWebCrawler(
      Clock clock,
      @Named("timeoutSeconds") int timeoutSeconds,
      @Named("popularWordCount") int popularWordCount,
      @Named("maxDepth") int maxDepth,
      @Named("ignoredUrls") List<Pattern> ignoredUrls,
      PageParserFactory pageParserFactory) {
    this.clock = clock;
    this.timeoutSeconds = timeoutSeconds;
    this.popularWordCount = popularWordCount;
    this.maxDepth = maxDepth;
    this.ignoredUrls = List.copyOf(ignoredUrls);
    this.pageParserFactory = pageParserFactory;
  }

  @Override
  @Profiled
  public CrawlResult crawl(List<String> startingUrls) {
    Instant deadline = clock.instant().plusSeconds(timeoutSeconds);
    Set<String> visitedUrls = new java.util.HashSet<>();
    Map<String, Integer> counts = new HashMap<>();

    for (String url : startingUrls) {
      crawlInternal(url, maxDepth, deadline, visitedUrls, counts);
    }

    return new CrawlResult(WordCounts.sort(counts, popularWordCount), visitedUrls.size());
  }

  private void crawlInternal(
      String url,
      int depth,
      Instant deadline,
      Set<String> visitedUrls,
      Map<String, Integer> counts) {
    if (depth <= 0 || isTimedOut(deadline) || isIgnored(url) || !visitedUrls.add(url)) {
      return;
    }

    PageParser.Result result = pageParserFactory.get(url).parse();
    for (Map.Entry<String, Integer> entry : result.getWordCounts().entrySet()) {
      counts.merge(entry.getKey(), entry.getValue(), Integer::sum);
    }

    if (depth == 1 || isTimedOut(deadline)) {
      return;
    }

    for (String link : result.getLinks()) {
      if (isTimedOut(deadline)) {
        return;
      }
      crawlInternal(link, depth - 1, deadline, visitedUrls, counts);
    }
  }

  private boolean isTimedOut(Instant deadline) {
    return clock.instant().isAfter(deadline);
  }

  private boolean isIgnored(String url) {
    return ignoredUrls.stream().anyMatch(pattern -> pattern.matcher(url).matches());
  }
}
