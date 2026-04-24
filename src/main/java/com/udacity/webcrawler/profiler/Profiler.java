package com.udacity.webcrawler.profiler;

import java.nio.file.Path;

public interface Profiler {
  <T> T wrap(Class<T> klass, T delegate);

  void writeData(Path path);
}
