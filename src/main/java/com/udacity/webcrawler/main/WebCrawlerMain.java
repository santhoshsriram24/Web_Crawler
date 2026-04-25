package com.udacity.webcrawler.main;

import com.udacity.webcrawler.Crawler;
import com.udacity.webcrawler.WebCrawlerModule;
import com.udacity.webcrawler.json.CrawlerConfiguration;
import com.udacity.webcrawler.json.ConfigurationLoader;
import com.udacity.webcrawler.json.CrawlResult;
import com.udacity.webcrawler.json.CrawlResultWriter;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.udacity.webcrawler.profiler.Profiler;
import java.nio.file.Path;

public final class WebCrawlerMain {
  private WebCrawlerMain() {
  }

  public static void main(String[] args) {
    if (args.length != 1) {
      throw new IllegalArgumentException("Usage: WebCrawlerMain <config-file-path>");
    }

    CrawlerConfiguration config = ConfigurationLoader.read(Path.of(args[0]));
    Injector injector = Guice.createInjector(new WebCrawlerModule(config));
    Crawler crawler = injector.getInstance(Crawler.class);
    Profiler profiler = injector.getInstance(Profiler.class);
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
