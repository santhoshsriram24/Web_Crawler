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

  public static void write(CrawlResult result, Path outputPath) {
    if (outputPath == null) {
      try {
        writeToWriter(result, new OutputStreamWriter(System.out, StandardCharsets.UTF_8), false);
      } catch (IOException e) {
        throw new IllegalStateException("Failed to write crawl result to stdout", e);
      }
      return;
    }

    try {
      Path parent = outputPath.getParent();
      if (parent != null) {
        Files.createDirectories(parent);
      }
      try (Writer writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
        writeToWriter(result, writer, true);
      }
    } catch (IOException e) {
      throw new IllegalStateException("Failed to write crawl result to " + outputPath, e);
    }
  }

  public static void write(CrawlResult result, String outputPath) {
    if (outputPath == null || outputPath.isBlank()) {
      write(result, (Path) null);
      return;
    }

    write(result, Path.of(outputPath));
  }

  private static void writeToWriter(CrawlResult result, Writer writer, boolean closeWriter) throws IOException {
    if (closeWriter) {
      GSON.toJson(result, writer);
      return;
    }
    GSON.toJson(result, writer);
    writer.write(System.lineSeparator());
    writer.flush();
  }
}
