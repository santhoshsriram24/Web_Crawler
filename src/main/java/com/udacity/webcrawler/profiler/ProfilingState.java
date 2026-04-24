package com.udacity.webcrawler.profiler;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.LongSummaryStatistics;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ProfilingState {
  private final Map<String, LongSummaryStatistics> stats = new ConcurrentHashMap<>();

  public void record(Class<?> klass, String methodName, Duration elapsed) {
    String key = klass.getName() + "#" + methodName;
    stats.compute(key, (k, existing) -> {
      LongSummaryStatistics target = existing == null ? new LongSummaryStatistics() : existing;
      target.accept(elapsed.toNanos());
      return target;
    });
  }

  public void write(Path path) {
    if (path == null) {
      Writer writer = new OutputStreamWriter(System.out, StandardCharsets.UTF_8);
      try {
        render(writer);
        writer.flush();
      } catch (IOException e) {
        throw new IllegalStateException("Failed writing profile data to stdout", e);
      }
      return;
    }

    try {
      Path parent = path.getParent();
      if (parent != null) {
        Files.createDirectories(parent);
      }
      try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
        render(writer);
      }
    } catch (IOException e) {
      throw new IllegalStateException("Failed writing profile data to " + path, e);
    }
  }

  private void render(Writer writer) throws IOException {
    for (Map.Entry<String, LongSummaryStatistics> entry : stats.entrySet()) {
      LongSummaryStatistics value = entry.getValue();
      writer.write(String.format(
          "%s count=%d minNs=%d maxNs=%d avgNs=%.2f%n",
          entry.getKey(),
          value.getCount(),
          value.getMin(),
          value.getMax(),
          value.getAverage()));
    }
  }
}
