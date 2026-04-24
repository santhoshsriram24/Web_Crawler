package com.udacity.webcrawler.json;

import java.util.List;

public final class Configuration {
  private final List<String> startPages;
  private final List<String> ignoredUrls;
  private final List<String> ignoredWords;
  private final int maxDepth;
  private final int timeoutSeconds;
  private final int popularWordCount;
  private final int threadCount;
  private final int parserTimeoutMillis;
  private final String profileOutputPath;
  private final String resultPath;

  public Configuration(
      List<String> startPages,
      List<String> ignoredUrls,
      List<String> ignoredWords,
      int maxDepth,
      int timeoutSeconds,
      int popularWordCount,
      int threadCount,
      int parserTimeoutMillis,
      String profileOutputPath,
      String resultPath) {
    this.startPages = startPages;
    this.ignoredUrls = ignoredUrls;
    this.ignoredWords = ignoredWords;
    this.maxDepth = maxDepth;
    this.timeoutSeconds = timeoutSeconds;
    this.popularWordCount = popularWordCount;
    this.threadCount = threadCount;
    this.parserTimeoutMillis = parserTimeoutMillis;
    this.profileOutputPath = profileOutputPath;
    this.resultPath = resultPath;
  }

  public List<String> getStartPages() {
    return startPages;
  }

  public List<String> getIgnoredUrls() {
    return ignoredUrls;
  }

  public List<String> getIgnoredWords() {
    return ignoredWords;
  }

  public int getMaxDepth() {
    return maxDepth;
  }

  public int getTimeoutSeconds() {
    return timeoutSeconds;
  }

  public int getPopularWordCount() {
    return popularWordCount;
  }

  public int getThreadCount() {
    return threadCount;
  }

  public int getParserTimeoutMillis() {
    return parserTimeoutMillis;
  }

  public String getProfileOutputPath() {
    return profileOutputPath;
  }

  public String getResultPath() {
    return resultPath;
  }
}
