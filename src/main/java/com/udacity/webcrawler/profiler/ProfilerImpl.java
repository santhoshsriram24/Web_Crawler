package com.udacity.webcrawler.profiler;

import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.time.Clock;
import javax.inject.Inject;

public final class ProfilerImpl implements Profiler {
  private final Clock clock;
  private final ProfilingState profilingState;

  @Inject
  public ProfilerImpl(Clock clock) {
    this.clock = clock;
    this.profilingState = new ProfilingState();
  }

  @Override
  public <T> T wrap(Class<T> klass, T delegate) {
    Object proxy = Proxy.newProxyInstance(
        klass.getClassLoader(),
        new Class<?>[] {klass},
        new ProfilingMethodInterceptor(delegate, profilingState, clock));
    return klass.cast(proxy);
  }

  @Override
  public void writeData(Path path) {
    profilingState.write(path);
  }
}
