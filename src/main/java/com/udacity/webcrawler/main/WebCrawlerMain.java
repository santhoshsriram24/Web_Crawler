package com.udacity.webcrawler.main;

import com.udacity.webcrawler.Crawler;
import com.udacity.webcrawler.ParallelWebCrawler;
import com.udacity.webcrawler.json.Configuration;
import com.udacity.webcrawler.json.ConfigurationLoader;
import com.udacity.webcrawler.json.CrawlResult;
import com.udacity.webcrawler.json.CrawlResultWriter;
import com.udacity.webcrawler.parser.JsoupPageParserFactory;
import com.udacity.webcrawler.parser.PageParserFactory;
import com.udacity.webcrawler.profiler.Profiler;
import com.udacity.webcrawler.profiler.ProfilerImpl;
import java.nio.file.Path;
import java.time.Clock;
import java.util.concurrent.ForkJoinPool;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class WebCrawlerMain {
  private WebCrawlerMain() {
  }

  public static void main(String[] args) {
    if (args.length != 1) {
      throw new IllegalArgumentException("Usage: WebCrawlerMain <config-file-path>");
    }

    Configuration config = ConfigurationLoader.read(Path.of(args[0]));
    PageParserFactory parserFactory = new JsoupPageParserFactory(
        config.getIgnoredWords().stream().collect(Collectors.toSet()),
        config.getParserTimeoutMillis());

    Crawler crawler = new ParallelWebCrawler(
        Clock.systemUTC(),
        config.getTimeoutSeconds(),
        config.getPopularWordCount(),
        config.getMaxDepth(),
        config.getIgnoredUrls().stream().map(Pattern::compile).collect(Collectors.toList()),
        parserFactory,
        new ForkJoinPool(Math.max(2, config.getThreadCount())));

    Profiler profiler = new ProfilerImpl(Clock.systemUTC());
    Crawler profiledCrawler = profiler.wrap(Crawler.class, crawler);

    CrawlResult result = profiledCrawler.crawl(config.getStartPages());
    CrawlResultWriter.write(result, config.getResultPath());
    if (config.getProfileOutputPath() == null || config.getProfileOutputPath().isBlank()) {
      profiler.writeData(null);
    } else {
      profiler.writeData(Path.of(config.getProfileOutputPath()));
    }
  }
}
