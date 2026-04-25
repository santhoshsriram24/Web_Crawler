package com.udacity.webcrawler.json;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigurationLoader {
  private static final ObjectMapper MAPPER = new ObjectMapper()
      .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

  private ConfigurationLoader() {
  }

  public static CrawlerConfiguration read(Path path) {
    try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
      return read(reader);
    } catch (IOException e) {
      throw new IllegalStateException("Failed to read configuration from " + path, e);
    }
  }

  public static CrawlerConfiguration read(Reader reader) {
    try {
      String json = readAll(reader);
      if (!json.isEmpty() && json.charAt(0) == '\uFEFF') {
        json = json.substring(1);
      }
      return MAPPER.readValue(new StringReader(json), CrawlerConfiguration.class);
    } catch (IOException e) {
      throw new IllegalStateException("Failed to parse crawler configuration", e);
    }
  }

  private static String readAll(Reader reader) throws IOException {
    StringBuilder builder = new StringBuilder();
    char[] buffer = new char[4096];
    int read;
    while ((read = reader.read(buffer)) != -1) {
      builder.append(buffer, 0, read);
    }
    return builder.toString();
  }

  public static Configuration readLegacy(Path path) {
    CrawlerConfiguration config = read(path);
    return new Configuration(
        config.getStartPages(),
        config.getIgnoredUrls(),
        config.getIgnoredWords(),
        config.getMaxDepth(),
        config.getTimeoutSeconds(),
        config.getPopularWordCount(),
        config.getThreadCount(),
        config.getParserTimeoutMillis(),
        config.getProfileOutputPath(),
        config.getResultPath());
  }
}
