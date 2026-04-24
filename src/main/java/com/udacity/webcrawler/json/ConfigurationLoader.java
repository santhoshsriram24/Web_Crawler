package com.udacity.webcrawler.json;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class ConfigurationLoader {
  private static final Gson GSON = new Gson();

  private ConfigurationLoader() {
  }

  public static Configuration read(Path path) {
    try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
      ConfigFile config = GSON.fromJson(reader, ConfigFile.class);
      return new Configuration(
          defaultList(config.startPages),
          defaultList(config.ignoredUrls),
          defaultList(config.ignoredWords),
          defaultInt(config.maxDepth, 3),
          defaultInt(config.timeoutSeconds, 3),
          defaultInt(config.popularWordCount, 10),
          defaultInt(config.threadCount, Math.max(2, Runtime.getRuntime().availableProcessors())),
          defaultInt(config.parserTimeoutMillis, 3000),
          config.profileOutputPath,
          config.resultPath);
    } catch (IOException e) {
      throw new IllegalStateException("Failed to read configuration from " + path, e);
    }
  }

  private static List<String> defaultList(List<String> values) {
    return values == null ? List.of() : List.copyOf(values);
  }

  private static int defaultInt(Integer value, int defaultValue) {
    return value == null ? defaultValue : value;
  }

  private static final class ConfigFile {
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
  }
}
