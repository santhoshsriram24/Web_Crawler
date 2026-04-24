package com.udacity.webcrawler.json;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class CrawlResultWriter {
  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

  private CrawlResultWriter() {
  }

  public static void write(CrawlResult result, String outputPath) {
    if (outputPath == null || outputPath.isBlank()) {
      Writer writer = new OutputStreamWriter(System.out, StandardCharsets.UTF_8);
      try {
        GSON.toJson(result, writer);
        writer.write(System.lineSeparator());
        writer.flush();
      } catch (IOException e) {
        throw new IllegalStateException("Failed to write crawl result to stdout", e);
      }
      return;
    }

    Path target = Path.of(outputPath);
    try {
      Path parent = target.getParent();
      if (parent != null) {
        Files.createDirectories(parent);
      }
      try (Writer writer = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
        GSON.toJson(result, writer);
      }
    } catch (IOException e) {
      throw new IllegalStateException("Failed to write crawl result to " + outputPath, e);
    }
  }
}
