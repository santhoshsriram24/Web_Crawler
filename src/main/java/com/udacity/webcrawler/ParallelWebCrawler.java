package com.udacity.webcrawler;

import com.udacity.webcrawler.json.CrawlResult;
import com.udacity.webcrawler.parser.PageParser;
import com.udacity.webcrawler.parser.PageParserFactory;
import com.udacity.webcrawler.profiler.Profiled;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinTask;
import java.util.concurrent.RecursiveAction;
import java.util.regex.Pattern;
import javax.inject.Inject;
import javax.inject.Named;

public class ParallelWebCrawler implements Crawler {
  private final Clock clock;
  private final int timeoutSeconds;
  private final int popularWordCount;
  private final int maxDepth;
  private final List<Pattern> ignoredUrls;
  private final PageParserFactory pageParserFactory;
  private final ForkJoinPool pool;

  @Inject
  public ParallelWebCrawler(
      Clock clock,
      @Named("timeoutSeconds") int timeoutSeconds,
      @Named("popularWordCount") int popularWordCount,
      @Named("maxDepth") int maxDepth,
      @Named("ignoredUrls") List<Pattern> ignoredUrls,
      PageParserFactory pageParserFactory,
      @Named("threadCount") int threadCount) {
    this(
        clock,
        timeoutSeconds,
        popularWordCount,
        maxDepth,
        ignoredUrls,
        pageParserFactory,
        new ForkJoinPool(Math.max(1, threadCount)));
  }

  public ParallelWebCrawler(
      Clock clock,
      int timeoutSeconds,
      int popularWordCount,
      int maxDepth,
      List<Pattern> ignoredUrls,
      PageParserFactory pageParserFactory,
      ForkJoinPool pool) {
    this.clock = clock;
    this.timeoutSeconds = timeoutSeconds;
    this.popularWordCount = popularWordCount;
    this.maxDepth = maxDepth;
    this.ignoredUrls = List.copyOf(ignoredUrls);
    this.pageParserFactory = pageParserFactory;
    this.pool = pool;
  }

  @Override
  @Profiled
  public CrawlResult crawl(List<String> startingUrls) {
    Instant deadline = clock.instant().plusSeconds(timeoutSeconds);
    Set<String> visitedUrls = ConcurrentHashMap.newKeySet();
    ConcurrentMap<String, Integer> counts = new ConcurrentHashMap<>();

    List<CrawlAction> roots = new ArrayList<>();
    for (String url : startingUrls) {
      roots.add(new CrawlAction(url, maxDepth, deadline, visitedUrls, counts));
    }

    List<ForkJoinTask<?>> tasks = new ArrayList<>(roots.size());
    for (CrawlAction root : roots) {
      tasks.add(pool.submit(root));
    }
    for (ForkJoinTask<?> task : tasks) {
      task.join();
    }

    return new CrawlResult(WordCounts.sort(counts, popularWordCount), visitedUrls.size());
  }

  private boolean isTimedOut(Instant deadline) {
    return clock.instant().isAfter(deadline);
  }

  private boolean isIgnored(String url) {
    return ignoredUrls.stream().anyMatch(pattern -> pattern.matcher(url).matches());
  }

  private final class CrawlAction extends RecursiveAction {
    private final String url;
    private final int depth;
    private final Instant deadline;
    private final Set<String> visitedUrls;
    private final ConcurrentMap<String, Integer> counts;

    private CrawlAction(
        String url,
        int depth,
        Instant deadline,
        Set<String> visitedUrls,
        ConcurrentMap<String, Integer> counts) {
      this.url = url;
      this.depth = depth;
      this.deadline = deadline;
      this.visitedUrls = visitedUrls;
      this.counts = counts;
    }

    @Override
    protected void compute() {
      if (depth <= 0 || isTimedOut(deadline) || isIgnored(url)) {
        return;
      }

      if (!visitedUrls.add(url)) {
        return;
      }

      PageParser.Result result = pageParserFactory.get(url).parse();
      for (Map.Entry<String, Integer> entry : result.getWordCounts().entrySet()) {
        counts.merge(entry.getKey(), entry.getValue(), Integer::sum);
      }

      if (depth == 1 || isTimedOut(deadline)) {
        return;
      }

      List<CrawlAction> subtasks = new ArrayList<>();
      for (String link : result.getLinks()) {
        if (isTimedOut(deadline)) {
          break;
        }
        subtasks.add(new CrawlAction(link, depth - 1, deadline, visitedUrls, counts));
      }
      invokeAll(subtasks);
    }
  }
}
