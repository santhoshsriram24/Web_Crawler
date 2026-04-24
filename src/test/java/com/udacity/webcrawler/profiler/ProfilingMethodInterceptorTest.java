package com.udacity.webcrawler.profiler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Proxy;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class ProfilingMethodInterceptorTest {
  @Test
  void returnsOriginalValue() {
    TestApi api = proxied(new TestApiImpl());
    assertEquals("ok", api.profiledMethod());
  }

  @Test
  void rethrowsOriginalException() {
    TestApi api = proxied(new TestApiImpl());
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, api::alwaysThrows);
    assertEquals("boom", ex.getMessage());
  }

  @Test
  void equalsStillWorks() {
    TestApi api = proxied(new TestApiImpl());
    assertEquals(true, api.equals(api));
  }

  private TestApi proxied(TestApi delegate) {
    Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
    ProfilingState state = new ProfilingState();
    return (TestApi) Proxy.newProxyInstance(
        TestApi.class.getClassLoader(),
        new Class<?>[] {TestApi.class},
        new ProfilingMethodInterceptor(delegate, state, clock));
  }

  interface TestApi {
    String profiledMethod();

    String nonProfiledMethod();

    String alwaysThrows();
  }

  static class TestApiImpl implements TestApi {
    @Override
    @Profiled
    public String profiledMethod() {
      return "ok";
    }

    @Override
    public String nonProfiledMethod() {
      return "no-profile";
    }

    @Override
    @Profiled
    public String alwaysThrows() {
      throw new IllegalArgumentException("boom");
    }
  }
}
