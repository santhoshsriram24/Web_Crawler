package com.udacity.webcrawler.profiler;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

public final class ProfilingMethodInterceptor implements InvocationHandler {
  private final Object delegate;
  private final ProfilingState profilingState;
  private final Clock clock;

  public ProfilingMethodInterceptor(Object delegate, ProfilingState profilingState, Clock clock) {
    this.delegate = delegate;
    this.profilingState = profilingState;
    this.clock = clock;
  }

  @Override
  public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
    if (method.getDeclaringClass().equals(Object.class) && method.getName().equals("equals")) {
      Object other = args[0];
      if (other != null && Proxy.isProxyClass(other.getClass())) {
        InvocationHandler handler = Proxy.getInvocationHandler(other);
        if (handler instanceof ProfilingMethodInterceptor) {
          other = ((ProfilingMethodInterceptor) handler).delegate;
        }
      }
      return delegate.equals(other);
    }

    Method delegateMethod = delegate.getClass().getMethod(method.getName(), method.getParameterTypes());
    boolean shouldProfile = delegateMethod.isAnnotationPresent(Profiled.class);

    if (!shouldProfile) {
      try {
        return method.invoke(delegate, args);
      } catch (InvocationTargetException e) {
        throw e.getCause();
      } catch (IllegalAccessException e) {
        throw new IllegalStateException("Could not access intercepted method", e);
      }
    }

    Instant start = clock.instant();
    try {
      return method.invoke(delegate, args);
    } catch (InvocationTargetException e) {
      throw e.getCause();
    } catch (IllegalAccessException e) {
      throw new IllegalStateException("Could not access intercepted method", e);
    } finally {
      Instant end = clock.instant();
      profilingState.record(delegate.getClass(), method.getName(), Duration.between(start, end));
    }
  }
}
