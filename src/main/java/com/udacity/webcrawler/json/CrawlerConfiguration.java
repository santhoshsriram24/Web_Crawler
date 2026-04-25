package com.udacity.webcrawler.json;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import java.util.List;

@JsonDeserialize(builder = CrawlerConfiguration.Builder.class)
public final class CrawlerConfiguration {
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

  private CrawlerConfiguration(Builder builder) {
    this.startPages = immutableList(builder.startPages);
    this.ignoredUrls = immutableList(builder.ignoredUrls);
    this.ignoredWords = immutableList(builder.ignoredWords);
    this.maxDepth = defaultInt(builder.maxDepth, 3);
    this.timeoutSeconds = defaultInt(builder.timeoutSeconds, 3);
    this.popularWordCount = defaultInt(builder.popularWordCount, 10);
    this.threadCount = defaultInt(builder.threadCount, Math.max(2, Runtime.getRuntime().availableProcessors()));
    this.parserTimeoutMillis = defaultInt(builder.parserTimeoutMillis, 3000);
    this.profileOutputPath = builder.profileOutputPath;
    this.resultPath = builder.resultPath;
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

  private static List<String> immutableList(List<String> input) {
    return input == null ? List.of() : List.copyOf(input);
  }

  private static int defaultInt(Integer value, int fallback) {
    return value == null ? fallback : value;
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {
    private List<String> startPages;
    private List<String> ignoredUrls;
    private List<String> ignoredWords;
    private Integer maxDepth;
    private Integer timeoutSeconds;
    private Integer popularWordCount;
    private Integer threadCount;
    private Integer parserTimeoutMillis;
    private String profileOutputPath;
    private String resultPath;

    public Builder startPages(List<String> startPages) {
      this.startPages = startPages;
      return this;
    }

    public Builder ignoredUrls(List<String> ignoredUrls) {
      this.ignoredUrls = ignoredUrls;
      return this;
    }

    public Builder ignoredWords(List<String> ignoredWords) {
      this.ignoredWords = ignoredWords;
      return this;
    }

    public Builder maxDepth(Integer maxDepth) {
      this.maxDepth = maxDepth;
      return this;
    }

    public Builder timeoutSeconds(Integer timeoutSeconds) {
      this.timeoutSeconds = timeoutSeconds;
      return this;
    }

    public Builder popularWordCount(Integer popularWordCount) {
      this.popularWordCount = popularWordCount;
      return this;
    }

    public Builder threadCount(Integer threadCount) {
      this.threadCount = threadCount;
      return this;
    }

    public Builder parserTimeoutMillis(Integer parserTimeoutMillis) {
      this.parserTimeoutMillis = parserTimeoutMillis;
      return this;
    }

    public Builder profileOutputPath(String profileOutputPath) {
      this.profileOutputPath = profileOutputPath;
      return this;
    }

    public Builder resultPath(String resultPath) {
      this.resultPath = resultPath;
      return this;
    }

    public CrawlerConfiguration build() {
      return new CrawlerConfiguration(this);
    }
  }
}
