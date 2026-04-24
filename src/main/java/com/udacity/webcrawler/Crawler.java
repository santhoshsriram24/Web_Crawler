package com.udacity.webcrawler;

import com.udacity.webcrawler.json.CrawlResult;
import java.util.List;

public interface Crawler {
  CrawlResult crawl(List<String> startingUrls);
}
